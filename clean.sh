#!/usr/bin/env bash
# Remove generated output from the repository and each mod.

# ========== Safety and arguments ==========

set -euo pipefail

# Resolve the absolute path of clean.sh before changing directories.
script_path=$(realpath "${BASH_SOURCE[0]}")

# Checkout containing the mods.
root=$(dirname "$script_path")

cd -- "$root"

# The optional --dry-run flag lists directories without removing them.
dry_run=false

if (($# == 1)) && [[ $1 == --dry-run ]]; then
    dry_run=true
elif (($# != 0)); then
    echo 'Usage: ./clean.sh [--dry-run]' >&2
    exit 1
fi

# Check each parent separately so cleanup cannot traverse a symlink.
if [[ -L mods ]]; then
    echo 'Refusing to clean through a mods symlink.' >&2
    exit 1
fi

# ========== Variables ==========

# Repository root or mod directory currently being cleaned.
directory=''

# Generated directory name within the current project.
output=''

# ========== Functions ==========

# List a generated directory and remove it unless dry_run is set.
# Parameters
#   $1 is a path under a project whose parents have been checked.
# Returns 0 for success, missing directories and skipped symlinks.
# A deletion error stops cleanup with the failing command's status.
remove_generated_directory() {
    # Candidate directory to print or remove.
    local path=$1

    # The directory test follows symlinks. Check the link itself too, even if
    # its target is a valid directory.
    if [[ ! -d $path || -L $path ]]; then
        return 0
    fi

    printf '%s\n' "$path"
    if [[ $dry_run == false ]]; then
        rm -rf -- "$path"
    fi
}

# ========== Main ==========

# The first pass handles the checkout itself. Each remaining pass checks one
# direct child of mods/ and only the generated names listed below.
for directory in . mods/*; do
    if [[ ! -d $directory || -L $directory ]]; then
        continue
    fi

    for output in build dist tmp temp .tmp; do
        remove_generated_directory "$directory/$output"
    done

    # Keep cached dependencies. Only the temporary subdirectory is eligible,
    # and reaching it must not follow a linked .gradle directory.
    if [[ ! -L $directory/.gradle ]]; then
        remove_generated_directory "$directory/.gradle/.tmp"
    fi
done
