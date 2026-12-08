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

1. Commit and push everything for the release; CI must be green.
2. Push a tag: `git tag v<version> && git push origin v<version>` (semver, e.g.
   `v0.2.0`). `.github/workflows/release.yml` then:
   - builds both Minecraft versions with `-Pmod.version=<version>` (the tag is
     the source of the version; `mod.version` in `gradle.properties` only
     matters for local builds),
   - creates the GitHub release with generated notes and the two jars,
   - runs `publishMods` with those notes as the Modrinth changelog, which also
     uploads `README.modrinth.md` as the project page (run
     `./gradlew modrinthReadme` before the release when the README changed),
   - marks the new Modrinth versions client-only (the publish plugin can't).
3. Check the run: `gh run list --workflow release.yml --limit 1`.

The workflow needs the `MODRINTH_TOKEN` repository secret (scopes: create,
read and write versions; write projects). Locally, `./gradlew publishMods` is
a dry run unless `MODRINTH_TOKEN` is set.
