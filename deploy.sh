#!/usr/bin/env bash
# Install the current HaskellFam build in selected Linux Prism Launcher instances.
set -euo pipefail

project=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)
version=$(sed -n "s/^version = '\([^']*\)'/\1/p" "$project/build.gradle")
jar="haskellfam-$version.jar"
source_jar="$project/build/libs/$jar"

fail() { printf 'Error: %s\n' "$*" >&2; exit 1; }

clear_page() {
    if [[ -t 1 && ${TERM:-dumb} != dumb ]]; then
        clear -x 2>/dev/null || true
    fi
}

# These functions also run under Bash on remote hosts. Never print Java arguments:
# they can contain Minecraft session credentials.
game_status() {
    local game=$1 instance=${1%/*} proc comm cwd arg status=stopped
    local -a args
    [[ -r /proc/self/cmdline ]] || { echo unknown; return; }
    for proc in /proc/[0-9]*; do
        [[ -O $proc && -r $proc/comm ]] || continue
        read -r comm < "$proc/comm" || continue
        [[ $comm == java* || $comm == "Render thread" || $comm == "Client thread" ]] || continue
        if ! mapfile -d '' -t args < "$proc/cmdline"; then
            [[ -d $proc ]] || continue
            status=unknown
            continue
        fi
        cwd=$(readlink "$proc/cwd" 2>/dev/null || true)
        if [[ -z $cwd && -d $proc && ${#args[@]} -gt 0 ]]; then status=unknown; fi
        if [[ $cwd == "$instance" || $cwd == "$instance/"* || $proc/cwd -ef $game ]]; then
            echo running
            return
        fi
        for arg in "${args[@]}"; do
            if [[ $arg == "$instance" || $arg == *"$instance/"* || $arg == *"=$instance" ]]; then
                echo running
                return
            fi
        done
    done
    echo "$status"
}

list_instances() {
    local data=${XDG_DATA_HOME:-$HOME/.local/share} root dir pack game name
    local -a dirs=()
    local -A seen=()
    [[ -z $1 ]] || dirs+=("$1")
    for root in "$data/PrismLauncher" "$HOME/.local/share/PrismLauncher" \
            "$HOME/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher" \
            "$HOME/.config/PrismLauncher" "$HOME/.prismlauncher" "$HOME/PrismLauncher" \
            "$HOME/Applications/PrismLauncher" "$HOME"/snap/prismlauncher/{current,common}/.local/share/PrismLauncher; do
        [[ -d $root ]] || continue
        dirs+=("$root/instances")
        if [[ -r $root/prismlauncher.cfg ]]; then
            dir=$(sed -n 's/^InstanceDir=//p' "$root/prismlauncher.cfg")
            dir=${dir%$'\r'}
            [[ -n $dir ]] || continue
            [[ $dir == /* ]] || dir="$root/$dir"
            dirs+=("$dir")
        fi
    done
    for dir in "${dirs[@]}"; do
        for pack in "$dir"/*; do
            [[ -r $pack/instance.cfg || -f $pack/mmc-pack.json ]] || continue
            pack=$(realpath -e -- "$pack")
            game="$pack/minecraft"
            if [[ ! -d $game && -d $pack/.minecraft ]]; then game="$pack/.minecraft"; fi
            [[ -z ${seen[$game]+x} ]] || continue
            seen[$game]=1
            name=$(sed -n 's/^name=//p' "$pack/instance.cfg" 2>/dev/null || true)
            name=${name%$'\r'}
            printf '%s\0%s\0%s\0' "${name:-${pack##*/}}" "$game" "$(game_status "$game")"
        done
    done
}

require_instance() {
    [[ -f ${1%/*}/instance.cfg || -f ${1%/*}/mmc-pack.json ]] || fail "Prism instance missing for $1."
}

instance_status() {
    require_instance "$1"
    game_status "$1"
}

install_mod() (
    local input=$2 jar=$3 expected=$4 mods="$1/mods" tmp file digest
    [[ $input == /* ]] || input="$PWD/$input"
    require_instance "$1"
    mkdir -p -- "$mods"
    cd -- "$mods"
    tmp=$(mktemp .haskellfam-install.XXXXXXXX)
    trap 'rm -f -- "$tmp"' EXIT
    install -m 644 -- "$input" "$tmp"
    digest=$(sha256sum < "$tmp")
    [[ ${digest%% *} == "$expected" ]] || fail "Checksum mismatch. Existing mods were left alone."

    mv -fT -- "$tmp" "$jar"
    for file in haskellfam*.jar haskellfam*.jar.bak; do
        [[ -f $file && $file != "$jar" ]] || continue
        [[ $file =~ ^haskellfam(-[0-9]+(\.[0-9]+)*)?\.jar(\.bak)?$ ]] || continue
        rm -- "$file"
    done
)

# Send only our helpers and Bash-quoted arguments. Keep SSH diagnostics on the terminal.
on_client() {
    local client=$1
    shift
    if [[ -z ${remotes[client]} ]]; then
        "$@"
    else
        {
            printf 'set -euo pipefail\n'
            declare -f fail game_status list_instances require_instance instance_status install_mod
            printf '%q ' "$@"
            printf '\n'
        } | ssh -oBatchMode=no -oControlMaster=auto -oControlPersist=10m -S "$work/ssh-$client" "${remotes[client]}" bash -s
    fi
}

[[ -n $version && -f $source_jar ]] || fail "Missing $source_jar. Run ./gradlew build first."
work=$(mktemp -d /tmp/haskellfam-deploy.XXXXXXXX)
declare -a remotes=() games=() names=() labels=() uploads=()
close_connection() {
    local socket=$work/ssh-$1
    if [[ -S $socket ]]; then ssh -S "$socket" -O exit "${remotes[$1]}" >/dev/null 2>&1 || true; fi
    rm -f -- "$socket"
}

cleanup() {
    local i socket upload
    for i in "${!remotes[@]}"; do
        socket=$work/ssh-$i
        upload=${uploads[i]:-}
        if [[ -n $upload ]]; then
            ssh -oBatchMode=yes -S "$socket" "${remotes[i]}" "rm -f -- '$upload/mod.jar' && rmdir -- '$upload'" || true
        fi
        close_connection "$i"
    done
    rm -f -- "$work/list" "$work/mod.jar"
    rmdir -- "$work"
}
trap cleanup EXIT
cp -- "$source_jar" "$work/mod.jar"
unzip -tq "$work/mod.jar" >/dev/null || fail "Invalid JAR or unzip unavailable."
unzip -p "$work/mod.jar" fabric.mod.json | grep -E '"id"[[:space:]]*:[[:space:]]*"haskellfam"' >/dev/null \
    || fail "Not a HaskellFam mod JAR."
digest=$(sha256sum < "$work/mod.jar")
digest=${digest%% *}

page() {
    clear_page
    printf 'HaskellFam %s   /   %s\n\n' "$version" "$1"
}

# Read a single menu key. Only free text and multi-digit lists need Enter.
menu_key() {
    while true; do
        printf '%s  [q] Cancel  ' "$1"
        IFS= read -rsn1 key || exit 1
        key=${key,,}
        printf '\n'
        [[ $key != q ]] || exit 0
        if [[ -n $key && $2 == *"$key"* ]]; then return; fi
    done
}

add_host() {
    local i=${#games[@]} remote='' extra=${PRISM_INSTANCES:-} label=Local
    local name game status choice count existing
    local -a paths=() packs=()
    if [[ $1 == r ]]; then
        page 'Add remote'
        read -rp 'SSH alias or user@host (Enter to go back): ' remote
        [[ -n $remote ]] || return 0
        [[ $remote != q ]] || exit 0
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
        label=$remote
        extra=''
    fi

    remotes[i]=$remote
    while true; do
        page "Looking for Prism instances on $label"
        on_client "$i" list_instances "$extra" > "$work/list"
        [[ -s $work/list || -z $remote ]] && break

        page "No Prism instances found on $label"
        menu_key '[s] Skip host  [m] Enter instances directory manually' sm
        if [[ $key == s ]]; then
            close_connection "$i"
            unset 'remotes[i]'
            return 0
        fi
        while true; do
            read -rp 'Absolute path to the Prism instances directory: ' extra
            [[ $extra != q ]] || exit 0
            [[ $extra == /* ]] && break
            echo 'Use an absolute path.'
        done
    done

    page "Choose a modpack on $label"
    while IFS= read -r -d '' name && IFS= read -r -d '' game && IFS= read -r -d '' status; do
        packs+=("$name")
        paths+=("$game")
        printf '  [%d] %s  (%s)\n      %s\n\n' "${#paths[@]}" "$name" "$status" "$game"
    done < "$work/list"
    count=${#paths[@]}
    (( count )) || fail "No Prism instances found on $label. See README for custom instance paths."
    if (( count < 10 )); then
        menu_key "Choose 1–$count" "${digits:0:count}"
        choice=$key
    else
        while true; do
            read -rp "Choose 1–$count and press Enter (q to cancel): " choice
            [[ $choice != q ]] || exit 0
            if [[ $choice =~ ^[1-9][0-9]{0,5}$ ]] && (( choice <= count )); then break; fi
        done
    fi
    labels[i]=$label
    games[i]=${paths[choice-1]}
    names[i]=${packs[choice-1]}
    if [[ -z $remote ]]; then local_added=true; fi
}

digits=123456789
local_added=false
notice=''
while true; do
    page 'Select hosts'
    for i in "${!games[@]}"; do
        printf '  %s  →  %s\n' "${labels[i]}" "${names[i]}"
    done
    if [[ -n $notice ]]; then printf '\n%s\n' "$notice"; notice=''; fi
    printf '\n'
    options='[r] Add remote'
    keys=r
    if [[ $local_added == false ]]; then
        options="[l] Add local  $options"
        keys+=l
    fi
    if (( ${#games[@]} )); then
        options+='  [d] Done'
        keys+=d
    fi
    menu_key "$options" "$keys"
    if [[ $key != d ]]; then
        add_host "$key"
        continue
    fi

    while true; do
        page "Review $jar"
        all_stopped=true
        for i in "${!games[@]}"; do
            status=$(on_client "$i" instance_status "${games[i]}") || status=unknown
            [[ $status == stopped ]] || all_stopped=false
            printf '  %s  →  %s  [%s]\n    %s/mods\n\n' "${labels[i]}" "${names[i]}" "$status" "${games[i]}"
        done
        if [[ $all_stopped == true ]]; then
            echo 'Keep all games closed until deployment completes. Installation removes old HaskellFam JARs and backups.'
            menu_key '[y] Install  [r] Recheck  [b] Back' yrb
        else
            echo 'All selected games must report stopped before installation. Close Minecraft and recheck.'
            menu_key '[r] Recheck  [b] Back' rb
        fi
        case $key in
            y) break 2 ;;
            b) break ;;
        esac
    done
done

page 'Installing'
for i in "${!games[@]}"; do
    printf '  [%d/%d] %s  →  %s\n' "$((i+1))" "${#games[@]}" "${labels[i]}" "${names[i]}"
    remote=${remotes[i]}
    input=$work/mod.jar
    if [[ -n $remote ]]; then
        socket=$work/ssh-$i
        stage=$(ssh -S "$socket" "$remote" 'mktemp -d .haskellfam-deploy.XXXXXXXX')
        [[ $stage =~ ^\.haskellfam-deploy\.[[:alnum:]]{8}$ ]] || fail "Unexpected SFTP staging directory."
        uploads[i]=$stage
        input=$stage/mod.jar
        (cd "$work" && sftp -oControlPath="$socket" -oBatchMode=no -b - "$remote" <<< "@put mod.jar $input")
    fi
    on_client "$i" install_mod "${games[i]}" "$input" "$jar" "$digest"
    printf '        Installed\n'
done
printf '\nDeployment complete.\n'
