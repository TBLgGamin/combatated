---
name: combatated-release
description: Use when building a Combatated jar for testing, committing and pushing finished work, checking CI, or cutting a GitHub/Modrinth release.
---

# Combatated release

## Build a test jar

1. `./gradlew spotlessApply`
2. `./gradlew spotlessCheck build` (separate invocation: formats, compiles both
   versions with Error Prone and NullAway, runs the unit tests, boots a
   dedicated server per version)
3. Jars: `versions/26.3/build/libs/combatated-<version>+26.3.jar` and the same
   for 26.2. Hand over the path for the version the tester plays; they drop it
   in the instance's `mods/` next to Fabric API (Mod Menu for the config
   screen).

Gradle needs Java 17+ for its daemon. If `JAVA_HOME` points at a missing JDK,
set it for the call (Windows PowerShell:
`$env:JAVA_HOME="$env:USERPROFILE\.gradle\jdks\<jdk-25-dir>"; .\gradlew.bat ...`).

## When the tester reports a problem

- A crash report names the failing class and line: start there.
- `Could not execute entrypoint stage 'client'` means `enable` threw:
  often an `ItemStack` created too early (see AGENTS.md hard rule 3).
- `InvalidInjectionException` / mixin apply failed: the target or descriptor
  is wrong on that version; redo the javap check (`combatated-mixin`).
- "Nothing shows": check the feature's visibility rules (creative, F1, third
  person, debug screen), its config file in the instance, and whether the
  scenario can trigger it at all before you change code.

## Commit and push

- Conventional commits (`feat:`, `fix:`, `docs:`, `build:`...), one logical
  change per commit, body lines for what changed and why.
- The `.githooks` pre-commit hook runs `spotlessCheck`; `commit-msg` checks
  the conventional format. Enable them once per clone:
  `git config core.hooksPath .githooks`.
- Push `main`, then confirm CI: `gh run list --limit 1`, then
  `gh run view <id> --json conclusion`.

## Release

1. Bump `mod.version` in `gradle.properties` (semver; the jar version is
   `<mod.version>+<mc>`).
2. Build as above.
3. `gh release create v<version> versions/*/build/libs/combatated-<version>+*.jar --title "Combatated <version>" --notes "<changes>"`
   (exclude the `-sources` jars).
4. Modrinth: set `publish.modrinth` in `gradle.properties` and `MODRINTH_TOKEN`
   in the environment, then `./gradlew publishMods`. Without them it is a dry
   run. The project icon is `docs/media/modrinth-icon.png`; gallery images are
   in `docs/media/screenshots/`. `publishMods` also uploads `README.modrinth.md`
   as the project description (token scope "Write projects"); regenerate it
   with `./gradlew modrinthReadme` first.
