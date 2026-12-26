# HaskellFam build verification

Use JDK 25. If Java is missing from PATH, check the local Prism Launcher JDK at
`~/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/java/java-runtime-epsilon`.
Verify that both `java` and `javac` are available there before setting
`JAVA_HOME` for the build command.

## Gradle in restricted workspaces

1. Read `gradle/wrapper/gradle-wrapper.properties` for the pinned Gradle version
   and the distribution's SHA-256. Check for that exact distribution in the
   configured Gradle user home (typically `~/.gradle/wrapper/dists`) or as a
   local Gradle installation. The wrapper can download the distribution before
   processing `--offline`.
2. With the distribution cached, run `./gradlew --offline build` in a workspace
   with restricted networking. If the pinned version is already installed
   locally, its `bin/gradle --offline build` also works. Use the existing
   Gradle dependency cache when available.
3. On a cache miss, use the local verification path below. If a full Gradle
   build requires a download, handle the download as a separate action.
   Follow the environment's approval process for the specific official
   distribution URL pinned in the wrapper config and a writable temporary
   destination. Verify its pinned SHA-256 before extracting it, then run the
   build with normal workspace permissions. If the download is denied,
   continue with local verification.

## Local verification

- Compile with `javac --release 25` using the cached Minecraft and Fabric
  libraries. Look for Loom's Minecraft JARs under
  `.gradle/loom-cache/minecraftMaven/`, Fabric API modules under
  `build/processIncludeJars/`, and runtime libraries under Prism Launcher's
  `libraries/` directory. Match the dependency versions in `build.gradle`.
  For compilation, choose the Minecraft JAR with the access changes from
  `src/main/resources/haskellfam.classtweaker` already applied. Include
  MixinExtras on the compile classpath by extracting its nested JAR from the
  Fabric Loader JAR's `META-INF/jars/` directory to a writable temporary
  directory.
- When a mod JAR is needed, package the freshly compiled classes and current
  resources. Expand the project version in `fabric.mod.json` and include the
  Fabric API modules declared with `include(implementation(...))`, along with
  their nested JAR entries in `fabric.mod.json`. Put the result in
  `build/libs/`.
- Validate the JAR and use the cached game runtime to exercise the changed
  behavior where practical. State which checks ran and whether the Gradle
  build ran.
