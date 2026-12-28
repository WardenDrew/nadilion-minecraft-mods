#!/usr/bin/env bash
# Install Eclipse Temurin in this checkout without changing the system JDK.

# ========== Safety and arguments ==========

set -euo pipefail

# Absolute script path so callers can request the JDK from any directory.
script_path=$(realpath "${BASH_SOURCE[0]}")

# Checkout containing the JDK.
root=$(dirname "$script_path")

# The optional first argument chooses a JDK operation.
# install (default) reuses a valid JDK. update checks for a new patch.
# home prints the path. show also runs java -version.
action=${1:-install}

case $action in
    install | update | home | show) ;;
    *)
        echo 'JDK: Usage: ./jvm.sh [install|update|show|home]' >&2
        exit 1
        ;;
esac

# ========== Variables ==========

# Java major version pinned by the repository's Gradle configuration.
major=$(sed -n 's/^java_version=//p' "$root/gradle.properties")

# Destination for the verified installation.
home="$root/.java/jdk-$major"

# Adoptium's name for the Linux CPU architecture.
arch=''

# Temporary directory for staging and rollback.
work=''

# Adoptium endpoint for the latest HotSpot build of the requested major.
api="https://api.adoptium.net/v3/assets/latest/$major/hotspot"

# Filters the release by architecture, OS, package and vendor.
query=''

# HTTPS location of the selected JDK archive.
url=''

# Expected SHA-256 from Adoptium's package metadata.
checksum=''

# ========== Functions ==========

# Report a JDK setup error on standard error.
# Parameters
#   $@ contains the words of the diagnostic message.
# Returns nothing. Exits the script with status 1.
fail() {
    printf 'JDK: %s\n' "$*" >&2
    exit 1
}

# Check for both Java executables and the pinned major version.
# Parameters
#   $1 is the candidate JDK root.
# Returns 0 for a matching JDK and nonzero for an invalid or unreadable JDK.
check_jdk() {
    # JDK root containing bin/ and the release file.
    local directory=$1

    if [[ ! -x $directory/bin/java || ! -x $directory/bin/javac ]]; then
        return 1
    fi

    # The next character must be a dot or a closing quote. A request for Java
    # 25 should match 25 and 25.0.1 but never 250.
    grep -Eq "^JAVA_VERSION=\"$major([.\"])" "$directory/release"
}

# Download release metadata or an archive over HTTPS.
# Parameters
#   $1 is the source URL.
#   $2 is the destination file in the staging directory.
# Returns curl's exit status after any retries.
fetch() {
    curl --proto '=https' -fsSL --retry 3 --output "$2" "$1"
}

# Restore a displaced JDK on failure, then remove the staging directory.
# Parameters
#   None. The exit trap uses work and home.
# Returns 0 on success. A failed restore returns 1 and preserves the backup.
# Otherwise a removal error returns the status from rm.
cleanup() {
    # If the old JDK was moved aside but its replacement never arrived,
    # restore it first. On failure, leave the backup in the staging directory.
    if [[ -d $work/previous && ! -e $home ]]; then
        if ! mv -T -- "$work/previous" "$home"; then
            echo "Previous JDK preserved in $work/previous" >&2
            return 1
        fi
    fi

    rm -rf -- "$work"
}

# ========== Main ==========

if [[ ! $major =~ ^[1-9][0-9]*$ ]]; then
    fail 'Invalid java_version in gradle.properties'
fi

# build.sh captures home from standard output. Keep this path
# offline and print version details only for show.
if [[ $action == home || $action == show ]]; then
    if ! check_jdk "$home"; then
        fail "Run $root/jvm.sh to install JDK $major."
    fi
    echo "$home"
    if [[ $action == show ]]; then
        "$home/bin/java" -version
    fi
    exit 0
fi

if [[ $action == install ]] && check_jdk "$home"; then
    echo "Already installed: $home"
    exit 0
fi

case $(uname -m) in
    x86_64 | amd64)
        arch=x64
        ;;
    aarch64 | arm64)
        arch=aarch64
        ;;
    *)
        fail 'Unsupported CPU architecture'
        ;;
esac

mkdir -p "$root/.java"
work=$(mktemp -d "$root/.java/.install.XXXXXXXX")
trap cleanup EXIT

echo "Looking up Temurin $major for linux/$arch"
query="architecture=$arch&image_type=jdk&os=linux&vendor=eclipse"
fetch "$api?$query" "$work/assets.json"
url=$(jq -er '.[0].binary.package.link' "$work/assets.json")
checksum=$(jq -er '.[0].binary.package.checksum' "$work/assets.json")
if [[ ! $checksum =~ ^[0-9a-f]{64}$ ]]; then
    fail 'Missing SHA-256'
fi

# The saved digest identifies the archive used for this install. Skip the
# download only if the JDK still passes the executable and version checks.
if check_jdk "$home" && [[ -f $home/.sha256 ]] &&
    grep -Fxq "$checksum" "$home/.sha256"; then
    echo "Already current: $home"
    exit 0
fi

echo "Downloading ${url##*/}"
fetch "$url" "$work/archive"

# Verify the archive before extracting or running anything in it.
if ! printf '%s  %s\n' "$checksum" "$work/archive" |
    sha256sum --check --status; then
    fail 'Archive checksum mismatch'
fi

mkdir "$work/jdk"

# Temurin puts the JDK under a release-specific folder. Strip that first path
# component so bin/ and release land directly in the staging root.
tar --extract --gzip \
    --file "$work/archive" \
    --directory "$work/jdk" \
    --strip-components=1

if ! check_jdk "$work/jdk"; then
    fail "Archive does not contain JDK $major"
fi
"$work/jdk/bin/java" -version
"$work/jdk/bin/javac" -version
echo "$checksum" >"$work/jdk/.sha256"

# Keep both moves on the same filesystem for atomic renames.
if [[ -e $home ]]; then
    # Only replace an installation marked by this script. Preserve an unmarked
    # directory even when its name matches the requested JDK.
    if [[ ! -f $home/.sha256 ]]; then
        fail "Refusing to overwrite unmanaged directory $home"
    fi

    mv -T -- "$home" "$work/previous"
fi

mv -T -- "$work/jdk" "$home"
echo "Installed $home"
