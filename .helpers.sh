#!/usr/bin/env bash
# Shared catalog, dependency and deployment menu functions.

# ========== Safety and arguments ==========

# The callers enable strict mode and source this file without arguments.
# Resolve the helper's path without changing the caller's working directory.
script_path=$(realpath "${BASH_SOURCE[0]}")

# Repository containing mods.json.
repo_root=$(dirname "$script_path")

# ========== Variables ==========

# Fabric IDs in the order listed in mods.json.
declare -a catalog=()

# Requested mods with each dependency listed first.
declare -a selected=()

# Release version by Fabric ID.
declare -A versions=()

# Display name by Fabric ID.
declare -A titles=()

# Gradle project name by Fabric ID.
declare -A projects=()

# Space-separated required IDs by Fabric ID.
declare -A dependencies=()

# ========== Functions ==========

# Report a build or deployment error on standard error.
# Parameters
#   $@ contains the words of the diagnostic message.
# Returns nothing. Exits the current shell with status 1.
fail() {
    printf 'Error: %s\n' "$*" >&2
    exit 1
}

# Read one single-line string from a JSON object.
# Parameters
#   $1 is the jq field path, such as .version.
#   $2 is the JSON object to inspect.
# Returns 0 and prints the decoded value. An invalid field stops the caller.
json_string() {
    # Field path supplied by the caller.
    local field=$1

    # JSON text containing the field.
    local record=$2

    # Encoded field used to check its type.
    local value

    # Keep the JSON quotes for validation. With raw output, the number 1
    # and the string "1" would look identical.
    value=$(jq -c "$field" <<<"$record")

    # A JSON string starts with a quote. Reject escaped line breaks before
    # decoding because command substitution strips trailing newlines.
    if [[ $value != \"* || $value == *'\n'* || $value == *'\r'* ]]; then
        fail "Expected a single-line string for $field."
    fi

    jq -r '.' <<<"$value"
}

# Validate and store a mod's direct dependencies.
# Parameters
#   $1 is the full Fabric ID.
#   $2 is the mod record from mods.json.
# Returns 0 with dependencies set. Invalid entries stop the script.
load_dependencies() {
    # Mod that requires the dependencies.
    local id=$1

    # JSON record for that mod.
    local record=$2

    # Optional JSON array of required IDs.
    local depends

    # One encoded dependency per line.
    local required

    # Current dependency before stripping quotes.
    local dependency

    dependencies[$id]=''
    depends=$(jq -c '.depends' <<<"$record")

    # jq reports a missing field as null. Both forms below mean this mod
    # can be selected without pulling in another catalog entry.
    if [[ $depends == null || $depends == '[]' ]]; then
        return
    fi

    # jq's .[] also iterates objects. Check for an array before using it.
    if [[ $depends != '['* ]]; then
        fail "Expected an array of dependencies for $id."
    fi

    required=$(jq -c '.[]' <<<"$depends")

    # Empty IFS preserves whitespace so invalid IDs cannot be trimmed into
    # valid ones. The regex captures only letters, digits and underscores.
    # BASH_REMATCH[1] is therefore safe to store in a space-separated list.
    while IFS= read -r dependency; do
        if [[ ! $dependency =~ ^\"([a-z][a-z0-9_]*)\"$ ]]; then
            fail "Invalid dependency for $id."
        fi

        dependencies[$id]+="${BASH_REMATCH[1]} "
    done <<<"$required"
}

# Read mods.json, validate each entry and populate the shared maps.
# Parameters
#   None.
# Returns 0 with catalog in file order. Invalid entries stop the script.
load_catalog() {
    # Catalog shared by both scripts.
    local file="$repo_root/mods.json"

    # Prefix stripped from each Fabric ID.
    local prefix

    # JSON array of mod records.
    local mods

    # One compact JSON record per line.
    local rows

    # Mod currently being validated.
    local record

    # Full Fabric ID used as the catalog key.
    local id

    # Release used in the JAR filename.
    local version

    # Display name used in metadata and menus.
    local title

    # Gradle name and mod directory.
    local project

    # Project names already claimed by a mod.
    local -A seen_projects=()

    prefix=$(jq -r '.projectPrefix' "$file")

    # Without a prefix the full Fabric ID is also the directory name.
    if [[ $prefix == null ]]; then
        prefix=''
    fi

    mods=$(jq -c '.mods' "$file")

    # Require at least one project before constructing a Gradle command.
    if [[ $mods != '['* || $mods == '[]' ]]; then
        fail 'Expected a nonempty mods array in mods.json.'
    fi

    # Capture jq's output first so a parse failure stops the script.
    # Feeding the loop with <<< keeps its array updates in this shell.
    rows=$(jq -c '.[]' <<<"$mods")

    while IFS= read -r record; do
        id=$(json_string .id "$record")
        version=$(json_string .version "$record")
        title=$(json_string .name "$record")

        # Remove only a matching literal prefix. For example, ndln_lib
        # builds in mods/lib but keeps ndln_lib in its JAR filename.
        project=${id#"$prefix"}

        # Both names become path components. The full ID must also meet
        # Fabric's length constraint, even when the project name is short.
        if [[ ! $id =~ ^[a-z][a-z0-9_]{1,63}$ ||
            ! $project =~ ^[a-z][a-z0-9_]*$ ]]; then
            fail "Invalid mod ID or project: $id"
        fi
        if [[ $id == all || $project == all ]]; then
            fail 'Reserved mod selection: all'
        fi

        # Two distinct IDs can map to one directory after prefix removal.
        # The :- expansion treats a missing key as empty under set -u.
        if [[ -n ${projects[$id]:-} || -n ${seen_projects[$project]:-} ]]; then
            fail "Duplicate ID or project in mods.json: $id"
        fi

        # Deployment recognizes old releases by this same dotted numeric
        # version format when deciding which JARs it can remove.
        if [[ ! $version =~ ^[0-9]+(\.[0-9]+)*$ ||
            ! $title =~ [^[:space:]] ]]; then
            fail "Invalid version or name for $id."
        fi

        catalog+=("$id")
        versions[$id]=$version
        titles[$id]=$title
        projects[$id]=$project
        seen_projects[$project]=1

        load_dependencies "$id" "$record"
    done <<<"$rows"
}

# Visit required mods first and add each mod to selected once.
# Parameters
#   $1 is the Fabric ID to visit.
# Returns 0 if added or already complete. Missing IDs and cycles are fatal.
include_mod() {
    # Current node in the dependency graph.
    local id=$1

    # Next required ID to visit.
    local dependency

    # Direct dependencies of this mod.
    local -a required

    if [[ -z ${versions[$id]:-} ]]; then
        fail "Missing required mod $id in mods.json."
    fi

    # A completed mod was already added, often by another dependent.
    # A visiting mod is still waiting for its own dependencies. Reaching
    # it again means the current path loops back on itself.
    case ${state[$id]:-} in
        complete)
            return 0
            ;;
        visiting)
            fail "Circular dependency in mods.json at $id."
            ;;
    esac

    state[$id]=visiting

    # Bash's default IFS splits the validated dependency IDs at spaces.
    read -ra required <<<"${dependencies[$id]}"

    # Finish every dependency before appending this mod. This puts the
    # library first even if the catalog lists a gameplay mod before it.
    for dependency in "${required[@]}"; do
        include_mod "$dependency"
    done

    selected+=("$id")
    state[$id]=complete
}

# Expand the requested IDs into dependency order.
# Parameters
#   $@ lists the requested Fabric IDs in catalog order.
# Returns 0 with selected rebuilt. Invalid dependencies stop the script.
resolve_mods() {
    # Requested ID whose dependencies are being resolved.
    local id

    # Bash lets called functions see their caller's locals. Each recursive
    # include_mod call shares this map until resolve_mods returns.
    local -A state=()

    selected=()
    for id in "$@"; do
        include_mod "$id"
    done
}

# Clear the visible menu on terminals that support it.
# Parameters
#   None.
# Returns 0 even when the terminal cannot be cleared.
clear_page() {
    # TERM describes terminal capabilities. Skip clearing plain output.
    if [[ -t 1 && ${TERM:-dumb} != dumb ]]; then
        if ! clear -x 2>/dev/null; then
            return 0
        fi
    fi
}

# Draw the checkboxes and the current selection count.
# Parameters
#   $1 is the cursor row. Row zero toggles the entire list.
# Returns 0 after printing the menu. Uses checked from select_mods.
draw_mod_menu() {
    # Highlighted row.
    local cursor=$1

    # Number of mod rows.
    local total=${#catalog[@]}

    # Fabric ID displayed on the current mod row.
    local id

    # Row being drawn, including the toggle-all row.
    local i

    # Checkbox mark. A dash means some are checked.
    local mark

    # Cursor marker or a space for an inactive row.
    local pointer

    clear_page
    printf 'Select mods to deploy    %d/%d selected\n\n' \
        "${#checked[@]}" "$total"

    # Row zero summarizes the selection. The remaining rows start at one,
    # so subtract one before looking up a zero-based catalog entry.
    for ((i = 0; i <= total; i++)); do
        pointer=' '
        if ((i == cursor)); then
            pointer='>'
        fi
        mark=' '
        if ((i == 0)); then
            if ((${#checked[@]} == total)); then
                mark=x
            elif ((${#checked[@]})); then
                mark=-
            fi
            printf '%s [%s] Check all / Uncheck all\n\n' "$pointer" "$mark"
        else
            id=${catalog[i - 1]}
            if [[ -n ${checked[$id]:-} ]]; then
                mark=x
            fi
            printf '%s [%s] %s  %s  (%s)\n' \
                "$pointer" "$mark" "${titles[$id]}" "${versions[$id]}" "$id"
        fi
    done

    printf '\nRequired libraries are included automatically.\n'
    printf '%s   %s\n' \
        '↑/↓ Move   Space Toggle   a Toggle all' \
        'Enter Continue   q Cancel'
    if ((${#checked[@]} == 0)); then
        printf 'Select at least one mod to continue.\n'
    fi
}

# Toggle one checkbox or all checkboxes in the current menu.
# Parameters
#   $1 is the cursor row, with zero representing all mods.
#   $2 is the pressed key. A or a toggles all from any row.
# Returns 0 after updating the checked map owned by select_mods.
toggle_mod() {
    # Row targeted by Space.
    local cursor=$1

    # Toggle key pressed by the user.
    local key=$2

    # Fabric ID whose checkbox changes.
    local id

    # Number of selectable mods.
    local total=${#catalog[@]}

    # Space acts on the highlighted row. Pressing a or A toggles the whole
    # list, selecting every mod if only some are currently checked.
    if [[ $cursor == 0 || $key != ' ' ]]; then
        if ((${#checked[@]} == total)); then
            checked=()
        else
            for id in "${catalog[@]}"; do
                checked[$id]=1
            done
        fi
    else
        id=${catalog[cursor - 1]}
        if [[ -n ${checked[$id]:-} ]]; then
            unset 'checked[$id]'
        else
            checked[$id]=1
        fi
    fi
}

# Read the interactive selection and include required libraries.
# Parameters
#   None.
# Returns 0 with selected ready for deployment. Cancel exits the script with 0.
select_mods() {
    # Current row, initially the toggle-all row.
    local cursor=0

    # Last row number for cursor wrapping.
    local total=${#catalog[@]}

    # Fabric ID being checked or collected.
    local id

    # Key or escape sequence read from the terminal.
    local key

    # Checked IDs in catalog order.
    local -a requested=()

    # draw_mod_menu and toggle_mod share this local map. Only checked IDs
    # have entries, so its size is the number of checked boxes.
    local -A checked=()

    for id in "${catalog[@]}"; do
        checked[$id]=1
    done

    while true; do
        draw_mod_menu "$cursor"

        # Keep Space as input. read consumes Enter as a delimiter, leaving
        # an empty key for the confirmation branch below.
        IFS= read -rsn1 key

        # Escape alone cancels. Arrow keys send two more bytes.
        if [[ $key == $'\e' ]]; then
            if ! IFS= read -rsn2 -t 0.3 key; then
                exit 0
            fi
        fi

        # There are total + 1 rows including the toggle. Adding total
        # before taking the remainder moves up one row and wraps zero to
        # the last row without producing a negative array index.
        case $key in
            '[A' | k)
                cursor=$(((cursor + total) % (total + 1)))
                ;;
            '[B' | j)
                cursor=$(((cursor + 1) % (total + 1)))
                ;;
            ' ' | a | A)
                toggle_mod "$cursor" "$key"
                ;;
            '' | $'\r')
                if ((${#checked[@]} > 0)); then
                    break
                fi
                ;;
            q | Q)
                exit 0
                ;;
        esac
    done

    # Associative maps have no display order. Walk the catalog to preserve
    # the menu order, then add required libraries even if left unchecked.
    for id in "${catalog[@]}"; do
        if [[ -n ${checked[$id]:-} ]]; then
            requested+=("$id")
        fi
    done

    resolve_mods "${requested[@]}"
}

# ========== Main ==========

# This library has no entry point. Its callers load the catalog on demand.
