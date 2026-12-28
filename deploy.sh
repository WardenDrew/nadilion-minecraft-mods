#!/usr/bin/env bash
# Install selected Fabric mods in selected Linux Prism Launcher instances.

# ========== Safety and arguments ==========

set -euo pipefail

# No arguments. Select mods and destinations from the terminal menus.
if (($# != 0)); then
    echo 'Usage: ./deploy.sh' >&2
    exit 1
fi

if [[ ! -t 0 ]]; then
    echo 'Run ./deploy.sh in an interactive terminal.' >&2
    exit 1
fi

# script_dir locates the helpers beside the file named by BASH_SOURCE[0].
# Keep the caller's working directory for relative PRISM_INSTANCES paths.
script_dir=$(dirname -- "${BASH_SOURCE[0]}")

source "$script_dir/.helpers.sh"

# ========== Variables ==========

# Private directory for JAR copies, instance lists and SSH sockets.
work=''

# Verified JAR filename by Fabric ID.
declare -A jars=()

# Expected SHA-256 of the staged JAR by Fabric ID.
declare -A digests=()

# These arrays share the same index for each deployment destination.
# SSH address, or an empty string for the local host.
declare -a remotes=()

# Minecraft directory selected on each host.
declare -a games=()

# Prism display name for each chosen instance.
declare -a names=()

# Host name shown during review and installation.
declare -a labels=()

# Remote staging directory to delete on exit.
declare -a uploads=()

# Available keys when an instance number fits in one digit.
digits=123456789

# Whether the local machine already has a destination.
local_added=false

# Message to show once on the next host selection screen.
notice=''

# Most recent accepted choice from menu_key.
key=''

# Selected Fabric ID being prepared for deployment.
id=''

# Destination index for the installation loop.
i=0

# ========== Functions ==========

# Check whether the current user is running Minecraft in this instance.
# Never print Java arguments. They may contain session credentials.
# Parameters
#   $1 is the absolute Minecraft game directory.
# Returns 0 and prints running, stopped or unknown. An unreadable process
# can prevent a stopped result.
game_status() {
    # Game directory to match by path or inode.
    local game=$1

    # Parent Prism instance directory.
    local instance=${1%/*}

    # Current process directory under /proc.
    local proc

    # Process name used to find Java or game threads.
    local comm

    # Working directory of the process.
    local cwd

    # Process argument checked for the instance path.
    local arg

    # Fallback when no matching game is found.
    local status=stopped

    # Private process arguments. Do not print them.
    local -a args

    # Without access to process arguments we cannot confirm the game is
    # closed. The review screen only offers Install for a stopped result.
    if [[ ! -r /proc/self/cmdline ]]; then
        echo unknown
        return
    fi

    # Each numbered directory represents a process. Check only processes
    # owned by this user (-O). Minecraft may rename its Java main thread.
    for proc in /proc/[0-9]*; do
        if ! [[ -O $proc && -r $proc/comm ]]; then
            continue
        fi
        if ! read -r comm <"$proc/comm"; then
            continue
        fi
        if ! [[ $comm == java* || $comm == "Render thread" ||
            $comm == "Client thread" ]]; then
            continue
        fi

        # Linux separates arguments with NUL bytes, so a path containing
        # spaces stays in one entry. A process can exit during the scan.
        # If it still exists but cannot be read, remember the uncertainty
        # and keep looking for a definite match.
        if ! mapfile -d '' -t args <"$proc/cmdline"; then
            if ! [[ -d $proc ]]; then
                continue
            fi
            status=unknown
            continue
        fi

        if ! cwd=$(readlink "$proc/cwd" 2>/dev/null); then
            cwd=''
        fi

        # An empty command line can belong to a process that just exited.
        # A live candidate with arguments but no readable cwd is ambiguous.
        if [[ -z $cwd && -d $proc && ${#args[@]} -gt 0 ]]; then
            status=unknown
        fi

        # Match the instance itself or a child directory. The slash keeps
        # "Pack" from matching "Pack2". The -ef test also catches symlinks
        # that point at the same game directory under a different name.
        if [[ $cwd == "$instance" || $cwd == "$instance/"* ||
            $proc/cwd -ef $game ]]; then
            echo running
            return
        fi

        # Launchers can start Java elsewhere and pass the game directory
        # as a separate argument, part of a longer path, or --key=value.
        for arg in "${args[@]}"; do
            if [[ $arg == "$instance" || $arg == *"$instance/"* ||
                $arg == *"=$instance" ]]; then
                echo running
                return
            fi
        done
    done

    echo "$status"
}

# Find distinct Prism instances on the current client.
# Parameters
#   $1 is an extra instances directory to search first, or an empty string.
# Returns 0 and prints NUL-separated name, path and status triples.
# An empty result means no instances were found.
list_instances() {
    # XDG_DATA_HOME overrides the default under the client's HOME.
    # User data directory to search for Prism Launcher.
    local data=${XDG_DATA_HOME:-$HOME/.local/share}

    # Candidate Prism data directory.
    local root

    # Current instance search directory.
    local dir

    # Instance folder containing Prism metadata.
    local pack

    # Minecraft directory inside the instance.
    local game

    # Display name from instance.cfg, when present.
    local name

    # Instance directories to scan.
    local -a dirs=()

    # Game paths already reported to the caller.
    local -A seen=()

    # HOME is the current client's home. Check native and sandboxed installs.
    # Candidate Prism data directories in discovery order.
    local -a roots=(
        "$data/PrismLauncher"
        "$HOME/.local/share/PrismLauncher"
        "$HOME/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher"
        "$HOME/.config/PrismLauncher"
        "$HOME/.prismlauncher"
        "$HOME/PrismLauncher"
        "$HOME/Applications/PrismLauncher"
        "$HOME/snap/prismlauncher/current/.local/share/PrismLauncher"
        "$HOME/snap/prismlauncher/common/.local/share/PrismLauncher"
    )

    if [[ -n $1 ]]; then
        dirs+=("$1")
    fi
    # Search both the default location and any directory Prism specifies.
    # InstanceDir can be relative to the launcher root. Strip the trailing
    # carriage return before treating a config value as a Linux path.
    for root in "${roots[@]}"; do
        if ! [[ -d $root ]]; then
            continue
        fi
        dirs+=("$root/instances")
        if [[ -r $root/prismlauncher.cfg ]]; then
            dir=$(sed -n 's/^InstanceDir=//p' "$root/prismlauncher.cfg")
            dir=${dir%$'\r'}
            if [[ -z $dir ]]; then
                continue
            fi
            if [[ $dir != /* ]]; then
                dir="$root/$dir"
            fi
            dirs+=("$dir")
        fi
    done

    # Only a directory with Prism metadata is a candidate. A new instance
    # can have metadata before its first launch creates the game folder.
    for dir in "${dirs[@]}"; do
        for pack in "$dir"/*; do
            if ! [[ -r $pack/instance.cfg || -f $pack/mmc-pack.json ]]; then
                continue
            fi

            # Resolve aliases before comparing paths. Older packs may use
            # the hidden .minecraft directory instead of minecraft.
            pack=$(realpath -e -- "$pack")
            game="$pack/minecraft"
            if [[ ! -d $game && -d $pack/.minecraft ]]; then
                game="$pack/.minecraft"
            fi

            # The same pack can appear in several search roots. The +x
            # expansion yields x only if this path is already a map key.
            if [[ -n ${seen[$game]+x} ]]; then
                continue
            fi

            seen[$game]=1
            name=''
            if [[ -r $pack/instance.cfg ]]; then
                name=$(sed -n 's/^name=//p' "$pack/instance.cfg")
            fi
            name=${name%$'\r'}

            # Fall back to the final directory name when name is empty.
            # choose_instance reads these three NUL-terminated fields in
            # order, preserving spaces and newlines in paths over SSH.
            printf '%s\0%s\0%s\0' \
                "${name:-${pack##*/}}" "$game" "$(game_status "$game")"
        done
    done
}

# Verify the parent directory still contains Prism metadata.
# Parameters
#   $1 is the Minecraft directory to validate.
# Returns 0 for a recognized instance. Otherwise exits the client with 1.
require_instance() {
    if ! [[ -f ${1%/*}/instance.cfg || -f ${1%/*}/mmc-pack.json ]]; then
        fail "Prism instance missing for $1."
    fi
}

# Revalidate the selected Prism instance and check for a running game.
# Parameters
#   $1 is the selected game directory.
# Returns 0 and prints the game status. A missing instance fails the check.
instance_status() {
    require_instance "$1"
    game_status "$1"
}

# Remove older releases and backups of one mod in the current directory.
# Parameters
#   $1 is the exact Fabric ID to match.
#   $2 is an optional JAR filename to keep.
# Returns 0 after cleanup. A removal failure stops installation.
remove_versions() {
    # Fabric ID that must match the entire filename stem.
    local id=$1

    # New release that must survive cleanup.
    local keep=${2:-}

    # Candidate JAR or backup in the current directory.
    local file

    # The globs can also match unrelated mods that share the ID prefix.
    # The anchored regex below permits only the exact ID, an optional
    # numeric version, .jar and an optional .bak. For example, ndln_lib
    # can remove ndln_lib-1.0.jar.bak but must leave ndln_lib_extra.jar.
    for file in "$id"*.jar "$id"*.jar.bak; do
        if ! [[ -f $file && $file != "$keep" ]]; then
            continue
        fi
        if ! [[ $file =~ ^"$id"(-[0-9]+(\.[0-9]+)*)?\.jar(\.bak)?$ ]]; then
            continue
        fi

        rm -- "$file"
    done
}

# Verify and install one JAR in a subshell with its own cleanup trap.
# Parameters
#   $1 is the selected Minecraft directory.
#   $2 is the Fabric ID whose previous versions may be removed.
#   $3 is the local or uploaded source file on this client.
#   $4 is the final JAR filename.
#   $5 is the expected SHA-256 of the prepared copy.
# Returns 0 after replacement and cleanup. A failed check or file operation
# returns nonzero to the caller.
install_mod() (
    # Mod whose previous releases are eligible for removal.
    local id=$2

    # Path to the source JAR on this client.
    local input=$3

    # Filename to install inside mods/.
    local jar=$4

    # Trusted digest from prepare_jar.
    local expected=$5

    # Installation directory for this instance.
    local mods="$1/mods"

    # Temporary copy on the destination filesystem.
    local tmp

    # Output of sha256sum for the temporary copy.
    local digest

    # Resolve relative input against the client's starting directory, PWD.
    if [[ $input != /* ]]; then
        input="$PWD/$input"
    fi

    require_instance "$1"
    mkdir -p -- "$mods"
    cd -- "$mods"

    # Stage inside mods/ so the final rename stays on one filesystem.
    # The subshell's exit trap removes a partial copy on any failure.
    tmp=$(mktemp .mod-install.XXXXXXXX)
    trap 'rm -f -- "$tmp"' EXIT
    install -m 644 -- "$input" "$tmp"

    # sha256sum prints the digest followed by a space and a file marker.
    # Compare only the digest with the one recorded before choosing hosts.
    digest=$(sha256sum <"$tmp")
    if ! [[ ${digest%% *} == "$expected" ]]; then
        fail "Checksum mismatch. Existing mods were left alone."
    fi

    # Replace the target in one rename. -T prevents mv from putting the
    # temporary file inside a directory that happens to have the JAR name.
    mv -fT -- "$tmp" "$jar"

    remove_versions "$id" "$jar"
)

# Run a helper locally or send its definition and quoted arguments via SSH.
# Parameters
#   $1 is the client index in remotes.
#   $2 is the helper function to run.
#   $3 onward are its arguments. After shift, $@ is the entire command.
# Returns the local helper or SSH exit status and passes through its output.
on_client() {
    # Index identifying the host and its SSH socket.
    local client=$1

    # Remove the host index so both paths invoke the same helper with
    # the same arguments. A local call needs no SSH process.
    shift

    if [[ -z ${remotes[client]} ]]; then
        "$@"
    else
        # The remote machine needs Bash but no checkout. Send the helper
        # definitions and one invocation to bash -s on standard input.
        # The per-host socket lets later SSH and SFTP calls reuse the
        # connection. Standard output carries the helper's result.
        {
            printf 'set -euo pipefail\n'

            # Include every function the remote helpers call, including
            # fail from .helpers.sh. Local variables are not transferred.
            declare -f fail game_status list_instances \
                require_instance instance_status remove_versions install_mod

            # %q escapes each argument for Bash so a path with spaces or
            # shell metacharacters remains one literal argument.
            printf '%q ' "$@"

            printf '\n'
        } | ssh -oBatchMode=no \
            -oControlMaster=auto \
            -oControlPersist=10m \
            -S "$work/ssh-$client" \
            "${remotes[client]}" bash -s
    fi
}

# Close a shared SSH connection and discard its local control socket.
# Parameters
#   $1 is the host index in remotes.
# Returns the socket removal status. An expired SSH master is harmless.
close_connection() {
    # Local control socket for this host.
    local socket=$work/ssh-$1

    # The SSH master may have expired. Removing its socket is still safe.
    if [[ -S $socket ]]; then
        ssh -S "$socket" -O exit "${remotes[$1]}" >/dev/null 2>&1 ||
            true
    fi

    rm -f -- "$socket"
}

# Remove remote uploads and local staging files when deployment ends.
# Parameters
#   None.
# Returns 0 after local cleanup. Remote cleanup is best effort. Local file
# errors can return a nonzero status.
cleanup() {
    # Host index being cleaned up.
    local i

    # Shared control socket for this host.
    local socket

    # Validated remote staging directory, if one was created.
    local upload

    # The ! expansion yields assigned host indices, including a host still
    # being configured when the user cancels. Some have no upload yet.
    for i in "${!remotes[@]}"; do
        socket=$work/ssh-$i
        upload=${uploads[i]:-}

        # Remove only our upload before closing its connection. BatchMode
        # prevents a password prompt on exit. A lost connection should
        # still allow cleanup to continue on the remaining hosts.
        if [[ -n $upload ]]; then
            ssh -oBatchMode=yes -S "$socket" "${remotes[i]}" \
                "rm -f -- '$upload/mod.jar'
                 rmdir -- '$upload'" ||
                true
        fi

        close_connection "$i"
    done

    rm -f -- "$work/list" "$work"/*.jar
    rmdir -- "$work"
}

# Copy the catalog release and check its archive and Fabric metadata.
# Parameters
#   $1 is the selected Fabric ID.
# Returns 0 with jars and digests populated for this ID. An invalid JAR
# stops deployment before any host is modified.
prepare_jar() {
    # Catalog ID expected in fabric.mod.json.
    local id=$1

    # Release expected by the catalog.
    local version

    # Versioned filename for staging and installation.
    local jar

    # Full path to the build output in dist/.
    local source_jar

    # Fabric manifest read from the staged archive.
    local metadata

    # Checksum output for the staged copy.
    local digest

    # Actual Fabric ID from the manifest.
    local jar_id

    # Actual release from the manifest.
    local jar_version

    version=${versions[$id]}
    jar="$id-$version.jar"
    source_jar="$repo_root/dist/$jar"
    if ! [[ -f $source_jar ]]; then
        fail "Missing $source_jar. Run ./build.sh first."
    fi
    # All hosts receive the same snapshot even if a later build replaces
    # the file in dist/ while the deployment menu is open.
    cp -- "$source_jar" "$work/$jar"

    # Test the ZIP contents before trusting its manifest. Then check the
    # embedded ID and version because a renamed JAR can look correct.
    if ! unzip -tq "$work/$jar" >/dev/null; then
        fail "Invalid $jar or unzip unavailable."
    fi

    metadata=$(unzip -p "$work/$jar" fabric.mod.json)
    jar_id=$(json_string .id "$metadata")
    jar_version=$(json_string .version "$metadata")
    if [[ $jar_id != "$id" || $jar_version != "$version" ]]; then
        fail "Expected $id $version in $jar."
    fi

    # Save the digest alone. install_mod hashes the destination copy
    # independently before replacing a previously installed release.
    jars[$id]=$jar
    digest=$(sha256sum <"$work/$jar")
    digests[$id]=${digest%% *}
}

# Display the current deployment step and all selected filenames.
# Parameters
#   $1 is the title of the current step.
# Returns 0 after printing the page to the terminal.
page() {
    # Selected Fabric ID whose JAR name is being displayed.
    local id

    clear_page
    printf 'Mod deployment   /   %s\n\n' "$1"
    for id in "${selected[@]}"; do
        printf '  %s\n' "${jars[$id]}"
    done
    printf '\n'
}

# Read and normalize one allowed menu choice without requiring Enter.
# Parameters
#   $1 is the prompt to display.
#   $2 contains the permitted single-character keys.
# Returns 0 with the choice in key. Pressing q exits the script with 0.
# End of input stops deployment.
menu_key() {
    while true; do
        printf '%s  [q] Cancel  ' "$1"

        # An empty IFS keeps read from discarding whitespace.
        IFS= read -rsn1 key

        # Lowercase the key so each menu needs only one set of shortcuts.
        key=${key,,}

        printf '\n'
        if [[ $key == q ]]; then
            exit 0
        fi

        # Enter produces an empty key, which would match every string. Reject
        # it before checking the allowed keys.
        if [[ -n $key && $2 == *"$key"* ]]; then
            return
        fi
    done
}

# Find Prism instances and add one destination for a new host.
# Parameters
#   $1 is l for the local machine or r for an SSH destination.
# Returns 0 after adding a host or returning to the menu. Invalid addresses
# set notice. A failed client command stops deployment.
add_host() {
    # Next free host index.
    local i=${#games[@]}

    # SSH destination. Empty means the local machine.
    local remote=''

    # PRISM_INSTANCES adds a local directory to search before Prism defaults.
    local extra=${PRISM_INSTANCES:-}

    # Host label for menus and progress.
    local label=Local

    # Address checked for duplicate hosts.
    local existing

    if [[ $1 == r ]]; then
        page 'Add remote'
        read -rp 'SSH alias or user@host (Enter to go back): ' remote
        if [[ -z $remote ]]; then
            return 0
        fi
        if [[ $remote == q ]]; then
            exit 0
        fi

        # Accept a single SSH address or alias. A leading dash could make SSH
        # interpret the destination as an option.
        if [[ $remote == -* || $remote == *[[:space:]]* ]]; then
            notice='Invalid SSH destination.'
            return
        fi

        for existing in "${remotes[@]}"; do
            if [[ $remote == "$existing" ]]; then
                notice="$remote is already selected."
                return
            fi
        done

        # PRISM_INSTANCES belongs to this machine. Search the remote client's
        # own directories before asking for a custom path.
        label=$remote
        extra=''
    fi

    # Reserve the index before discovery so the exit trap can close SSH even
    # if the user cancels before choosing an instance.
    remotes[i]=$remote

    while true; do
        page "Looking for Prism instances on $label"

        # Bash variables cannot hold NUL bytes. Use a file so choose_instance
        # can read the original records.
        on_client "$i" list_instances "$extra" >"$work/list"

        # Only remote hosts offer manual retry. For an empty local list,
        # choose_instance points to the instructions for PRISM_INSTANCES.
        if [[ -s $work/list || -z $remote ]]; then
            break
        fi

        page "No Prism instances found on $label"
        menu_key '[s] Skip host  [m] Enter instances directory manually' sm

        # A skipped host has no entry in games. Release its socket and index
        # so the next host can safely reuse both.
        if [[ $key == s ]]; then
            close_connection "$i"
            unset 'remotes[i]'
            return 0
        fi

        while true; do
            read -rp 'Absolute path to the Prism instances directory: ' extra
            if [[ $extra == q ]]; then
                exit 0
            fi
            if [[ $extra == /* ]]; then
                break
            fi
            echo 'Use an absolute path.'
        done
    done

    choose_instance "$i" "$label"
    if [[ -z $remote ]]; then
        local_added=true
    fi
}

# Prompt for one instance from the last discovery result.
# Parameters
#   $1 is the new host index.
#   $2 is the host label displayed to the user.
# Returns 0 after saving the host label, path and instance name. An empty
# list stops deployment. Cancel exits the script with 0.
choose_instance() {
    # Destination index in labels, games and names.
    local i=$1

    # Host being configured.
    local label=$2

    # Display name of an instance from the discovery file.
    local name

    # Path to the game directory for that instance.
    local game

    # Last known game state for the listed instance.
    local status

    # One-based instance number entered by the user.
    local choice

    # Number of available instances on this host.
    local count

    # Game paths in menu order.
    local -a paths=()

    # Instance names matching the paths by index.
    local -a packs=()

    page "Choose a modpack on $label"

    # An empty IFS preserves spaces in the NUL-delimited instance fields.
    while IFS= read -r -d '' name &&
        IFS= read -r -d '' game &&
        IFS= read -r -d '' status; do
        packs+=("$name")
        paths+=("$game")
        printf '  [%d] %s  (%s)\n      %s\n\n' \
            "${#paths[@]}" "$name" "$status" "$game"
    done <"$work/list"

    count=${#paths[@]}
    if ((count == 0)); then
        fail "No Prism instances found on $label." \
            "See README for custom instance paths."
    fi

    # For up to nine choices, take the first count characters of 123456789 as
    # the allowed keys. With ten choices, 1 could also begin 10, so wait for
    # Enter before interpreting the number.
    if ((count < 10)); then
        menu_key "Choose 1–$count" "${digits:0:count}"
        choice=$key
    else
        while true; do
            read -rp "Choose 1–$count and press Enter (q to cancel): " choice
            if [[ $choice == q ]]; then
                exit 0
            fi

            # Bash arithmetic evaluates expressions. Require a short decimal
            # number with no leading zero before comparing it.
            if [[ $choice =~ ^[1-9][0-9]{0,5}$ ]] && ((choice <= count)); then
                break
            fi
        done
    fi

    # Menu choices start at one. Both arrays start at zero and were populated
    # together, so the same offset gives the path and its name.
    labels[i]=$label
    games[i]=${paths[choice - 1]}
    names[i]=${packs[choice - 1]}
}

# Recheck each game and offer installation only when all are stopped.
# Parameters
#   None.
# Returns 0 with key set to y for install or b for back. Cancel exits with 0.
review_hosts() {
    # Host index being reviewed.
    local i

    # Latest game state or unknown if the check failed.
    local status

    # True only if every check reports stopped.
    local all_stopped

    while true; do
        page 'Review'
        all_stopped=true

        # Discovery results can go stale while other hosts are added. Recheck
        # each instance on every pass. A failed SSH call or missing instance
        # blocks installation just like a running game.
        for i in "${!games[@]}"; do
            if ! status=$(on_client "$i" instance_status "${games[i]}"); then
                status=unknown
            fi
            if [[ $status != stopped ]]; then
                all_stopped=false
            fi
            printf '  %s  →  %s  [%s]\n    %s/mods\n\n' \
                "${labels[i]}" "${names[i]}" "$status" "${games[i]}"
        done

        # Restrict input along with the prompt. Without y in the allowed keys,
        # pressing it cannot start installation.
        if [[ $all_stopped == true ]]; then
            echo 'Keep all games closed until deployment completes.' \
                'Installation removes old JARs and backups for selected mods.'
            menu_key '[y] Install  [r] Recheck  [b] Back' yrb
        else
            echo 'All selected games must report stopped before installation.' \
                'Close Minecraft and recheck.'
            menu_key '[r] Recheck  [b] Back' rb
        fi

        # Recheck falls through to the next pass. Back and Install return to
        # select_hosts with the accepted choice still in key.
        case $key in
            y)
                return
                ;;
            b)
                return
                ;;
        esac
    done
}

# Collect destinations and show the review screen until confirmed.
# Parameters
#   None.
# Returns 0 only after installation is confirmed. Cancel exits with 0.
select_hosts() {
    # Index of the destination shown on the selection screen.
    local i

    # Menu keys allowed for the current set of hosts.
    local keys

    # Visible labels for those menu keys.
    local options

    while true; do
        page 'Select hosts'
        for i in "${!games[@]}"; do
            printf '  %s  →  %s\n' "${labels[i]}" "${names[i]}"
        done
        if [[ -n $notice ]]; then
            printf '\n%s\n' "$notice"
            notice=''
        fi
        printf '\n'

        # Keep the displayed actions and accepted keys in sync. Local can be
        # added once. Done requires at least one chosen instance.
        options='[r] Add remote'
        keys=r
        if [[ $local_added == false ]]; then
            options="[l] Add local  $options"
            keys+=l
        fi

        if ((${#games[@]})); then
            options+='  [d] Done'
            keys+=d
        fi

        menu_key "$options" "$keys"
        if [[ $key != d ]]; then
            add_host "$key"
            continue
        fi

        review_hosts

        # Back keeps the selected hosts and redraws the menu. Only an explicit
        # confirmation lets the main installation loop start.
        if [[ $key == y ]]; then
            return
        fi
    done
}

# Upload remote JARs as needed and install the selection on one host.
# Parameters
#   $1 is the index of a confirmed deployment destination.
# Returns 0 after installing all selected mods on this host. Transfer or
# installation failures stop the remaining work.
install_on_host() {
    # Index of the destination and its game directory.
    local i=$1

    # SSH destination, empty for the local host.
    local remote

    # Control socket shared between SSH and SFTP.
    local socket

    # Temporary remote directory created for this upload.
    local stage

    # Fabric ID currently being installed.
    local id

    # Verified filename for this mod.
    local jar

    # Local or remote source path passed to install_mod.
    local input

    printf '  [%d/%d] %s  →  %s\n' \
        "$((i + 1))" "${#games[@]}" "${labels[i]}" "${names[i]}"
    remote=${remotes[i]}

    # SSH and SFTP reuse the socket opened during discovery. A relative
    # staging path lets both clients find the upload from the login home.
    if [[ -n $remote ]]; then
        socket=$work/ssh-$i
        stage=$(ssh -S "$socket" "$remote" 'mktemp -d .mods-deploy.XXXXXXXX')

        # This name will appear in SFTP and cleanup commands. Accept only the
        # exact mktemp pattern, rejecting extra output or path segments.
        if ! [[ $stage =~ ^\.mods-deploy\.[[:alnum:]]{8}$ ]]; then
            fail "Unexpected SFTP staging directory."
        fi

        uploads[i]=$stage
    fi

    for id in "${selected[@]}"; do
        jar=${jars[$id]}
        input=$work/$jar

        # Each install finishes before the next transfer reuses mod.jar.
        # The subshell limits cd to this transfer. SFTP reads one command
        # from stdin (-b -), and @ suppresses the command echo.
        if [[ -n $remote ]]; then
            input=$stage/mod.jar
            (
                cd "$work"
                sftp -oControlPath="$socket" \
                    -oBatchMode=no \
                    -b - "$remote" <<<"@put $jar $input"
            )
        fi

        on_client "$i" install_mod "${games[i]}" \
            "$id" "$input" "$jar" "${digests[$id]}"
        printf '        Installed %s\n' "$jar"
    done
}

# ========== Main ==========

load_catalog
select_mods

work=$(mktemp -d /tmp/mods-deploy.XXXXXXXX)

# Register cleanup before the first copy or SSH connection. It runs on menu
# cancellation and on command failures under strict mode.
trap cleanup EXIT

# Validate every selected archive before prompting for destinations.
for id in "${selected[@]}"; do
    prepare_jar "$id"
done

select_hosts

page 'Installing'
for i in "${!games[@]}"; do
    install_on_host "$i"
done
printf '\nDeployment complete.\n'
