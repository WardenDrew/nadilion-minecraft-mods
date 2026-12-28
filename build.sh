#!/usr/bin/env bash
# Build all catalog projects and copy their release JARs to dist/.

# ========== Safety and arguments ==========

set -euo pipefail

# No arguments. The catalog determines the complete build.
if (($# != 0)); then
    echo 'Usage: ./build.sh' >&2
    exit 1
fi

# script_dir locates the helpers beside this script before we change directory.
script_dir=$(dirname -- "${BASH_SOURCE[0]}")

source "$script_dir/.helpers.sh"

# The helpers provide repo_root, the checkout containing mods.json.
cd "$repo_root"

if [[ -L dist ]]; then
    fail 'Refusing to copy JARs through a dist symlink.'
fi

# ========== Variables ==========

# Gradle project names to include in settings.gradle.
project_names=()

# Gradle -P arguments for each mod's ID, name and version.
properties=()

# Expected release JAR paths relative to the checkout.
jars=()

# Catalog ID being added to the build.
id=''

# Release JAR being checked before publication.
jar=''

# ========== Functions ==========

# Register one mod's Gradle properties and expected build output.
# Parameters
#   $1 is the full Fabric ID from the catalog.
# Returns 0 after appending to project_names, properties and jars.
# A missing build file stops the script before Gradle starts.
add_project() {
    # Key into the catalog maps.
    local id=$1

    # Gradle project name without the prefix.
    local project=${projects[$id]}

    # Source directory for this project.
    local directory="mods/$project"

    if [[ ! -f $directory/build.gradle ]]; then
        fail "Missing $directory/build.gradle for $id."
    fi

    project_names+=("$project")

    # Each array element is one Gradle argument. Keeping the entire name
    # property in one element preserves spaces in display names.
    properties+=(
        "-Pmod.$project.id=$id"
        "-Pmod.$project.name=${titles[$id]}"
        "-Pmod.$project.version=${versions[$id]}"
    )

    # Use the exact catalog version so an old release or a sources JAR left in
    # build/libs cannot be picked up by a wildcard.
    jars+=("$directory/build/libs/$id-${versions[$id]}.jar")
}

# ========== Main ==========

load_catalog

# Resolve every catalog entry together so missing or circular dependencies
# fail before Gradle runs.
resolve_mods "${catalog[@]}"

for id in "${selected[@]}"; do
    add_project "$id"
done

# Configure the build environment before invoking the stock Gradle wrapper.
JAVA_HOME=$(./jvm.sh home)
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
export GRADLE_USER_HOME="${GRADLE_USER_HOME:-$repo_root/.gradle}"

# modProjects lists all project names. The build task runs for each project.
./gradlew "-PmodProjects=${project_names[*]}" "${properties[@]}" build

# Verify the complete set before replacing any distribution files.
for jar in "${jars[@]}"; do
    if [[ ! -f $jar ]]; then
        fail "Missing build output: $jar"
    fi
done

mkdir -p dist

# Replace existing directory entries before copying. This avoids writing
# through a symlink where a previous JAR should be.
cp --remove-destination -- "${jars[@]}" dist/
