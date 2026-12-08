# Combatated

One Fabric mod of PvP features. Each feature can be switched on or off, and
every option lives in a JSON config file, which you edit by hand or in a
vanilla-style config screen that Mod Menu opens. Changes apply after a restart.

## Core values

Every change is judged against these four. A change that breaks one doesn't
ship, however useful it looks.

1. **Clean.** Small, readable code with one way of doing each thing. No dead
   code, speculative abstractions, commented-out blocks or TODOs. The build
   treats warnings as errors, and Error Prone and NullAway gate every compile.
2. **Opinionated.** Features do what we think is right for PvP. We pick good
   defaults and don't add an option for every possible preference. Opinion
   decides what a feature does. Customization decides how much of it you get.
3. **Lightweight and fast.** A disabled feature costs nothing: its mixins are
   never applied and its code never runs. Nothing allocates or does work per
   tick or per frame unless it has to. Dependencies are Fabric API only (Mod
   Menu is optional): no config libraries and no bundled jars.
4. **Highly customizable.** Every feature can be toggled, and every tunable
   value is an option in its JSON file. A missing or invalid option falls back
   to its own default without resetting the others. Options are edited in the
   JSON files or in a config screen, built from vanilla widgets only, that Mod
   Menu opens. Changes apply after a restart.

## Hard rules

Each of these broke the build or the game once. Check them before you hand
work back.

1. **Verify every Minecraft name with `javap` on every version** (26.2 and
   26.3) before you write it. There are no sources, and a wrong mixin target
   only fails when the client starts (`defaultRequire` is 1). The
   `combatated-mixin` skill has the commands.
2. **The build does not start a client.** `runGameTest` boots a dedicated
   server, so client entrypoints, client mixins and HUD code are only proven
   in a real client. Say so when you report work as done.
3. **Nothing from the item registry at enable time.** Features are enabled
   before item components are bound: `new ItemStack(...)` in `enable`, a
   constructor or a field initializer crashes the client. Use `ItemIcon`.
4. **No allocation on hot paths** (per frame, per tick, per packet): no
   `@WrapOperation` around calls with primitive arguments (`Operation.call`
   boxes them), no string building (use `CachedText`), no `new` per entity.
5. **Error Prone is strict** (`-Werror`): a public Javadoc needs a summary
   sentence; unused lambda parameters are `_`, unused method parameters start
   with `unused`; never compare objects with `==` (use `.is(...)` or
   `.equals`); parenthesize `a instanceof B b && c` used as a ternary
   condition.
6. **Format first, then build, as two invocations**: `spotlessApply`, then
   `spotlessCheck build`. In one invocation Stonecutter can generate the other
   version's sources before Spotless rewrites them.
7. **Every option change touches four places**: the `OptionSet`, the lang
   file, the README configuration table, and the feature row in the README if
   the behavior changed. After any README change, run `./gradlew modrinthReadme`
   so `README.modrinth.md` matches.
8. **Features that show information about other players** get a line in the
   README's server rules section.
9. **Don't launch a dev client to test** unless asked; the maintainer tests the jar
   (`versions/<mc>/build/libs/`) in a launcher instance. The screenshot task is
   the exception, when screenshots are asked for.

## Skills

| Skill | Use it for |
| --- | --- |
| `combatated-feature` | Adding or changing a feature: identity, options, labels, registration, docs |
| `combatated-mixin` | Finding a hook point and writing a mixin that works on every version |
| `combatated-release` | Building the jar, committing, pushing, checking CI, releasing |
| `combatated-screenshots` | Adding, changing or reshooting the README and Modrinth screenshots |

## Layout

| Path | What |
| --- | --- |
| `src/main/java/.../feature/` | Feature framework: `Feature`, `FeatureInfo`, `FeatureCategory`, `FeatureCatalog`, `FeatureToggles`, `FeatureLoader`, and the option model `Option`, `OptionSet`, `OptionsFile` |
| `src/main/java/.../mixin/` | Common mixins, one subpackage per feature, plus `CombatatedMixinPlugin` |
| `src/main/java/.../<feature>/` | Common (both sides) feature code |
| `src/client/java/.../client/` | Client-only code; Loom's split source sets stop it leaking into the server |
| `src/client/java/.../client/<feature>/` | One package per client feature |
| `src/client/java/.../client/ui/` | Shared visuals: `Theme` (`config/combatated/theme.json`), `HudPainter`, `HotbarLayout`, `CrosshairLayout`, `CachedText`, `ItemIcon` |
| `src/client/java/.../client/config/` | Config screen opened from Mod Menu; it is generated from every feature's options, so it needs no code per feature |
| `src/client/java/.../client/mixin/<feature>/` | Client mixins |
| `src/test/java/` | JUnit tests for logic that runs without a game |
| `src/gametest/java/` | Screenshot harness: client game test, Skywars arena, one `Scene` per picture (dev only, never in the jar) |
| `versions/<mc>/gradle.properties` | Per-Minecraft-version dependency pins (Stonecutter node) |
| `gradle/libs.versions.toml` | Build tooling versions (Dependabot updates these) |
| `stonecutter.gradle.kts` | Active Minecraft version and Spotless config |
| `build.gradle.kts` | Build for one Minecraft version; runs once per node |

## Config files and labels

The config file is `config/combatated/<feature_id>.json`. It holds `enabled`
plus the options, and is written with defaults on first launch. Toggling
`enabled` takes effect after a restart, because that is when mixins are
applied. Options also apply after a restart.

The config screen groups the features by `FeatureCategory` and lists every
option of each `OptionSet`. It needs lang keys in
`src/main/resources/assets/combatated/lang/en_us.json`:
`combatated.feature.<id>` and its `.tooltip`, `combatated.option.<id>.<name>`
with its `.tooltip` and, for a choice, one key per value
(`combatated.option.<id>.<name>.<value>`).

## Multiple Minecraft versions

[Stonecutter](https://stonecutter.kikugie.dev/) builds the same `src/` for
every version listed in `settings.gradle.kts`. `src/` always holds the code
of the active version (`stonecutter active` in `stonecutter.gradle.kts`).
Version-specific code uses comment conditions:

```java
//? if >=26.3 {
newApi();
//?} else
/*oldApi();*/
```

Inside a condition, use fully-qualified names instead of conditional imports:
the formatter reorders imports. Spotless restores `//?` after Palantir
rewrites it as `// ?`. Switch the active version before you edit code for
another version. Never edit `versions/*/build/generated`, because Stonecutter
generates it.

## Commands

| Task | Command |
| --- | --- |
| Git hooks (once per clone) | `git config core.hooksPath .githooks` |
| Format | `./gradlew spotlessApply` |
| Everything CI runs | `./gradlew spotlessCheck build` |
| Jars | `versions/<mc>/build/libs/combatated-<version>+<mc>.jar` |
| Client with hotswap | `./gradlew :26.3:runClient` in debug, then Build › Recompile (Ctrl+Shift+F9) |
| Dedicated server | `./gradlew :26.3:runServer` |
| Screenshots | `./gradlew :26.3:screenshots` (`-Pscenes=<scene or group>,...` for some); opens game windows |
| Modrinth page text | `./gradlew modrinthReadme` (regenerate `README.modrinth.md` after every README change) |
| Release | push a `v<version>` tag: `.github/workflows/release.yml` builds, creates the GitHub release with generated notes and publishes to Modrinth |
| Publish dry run | `./gradlew publishMods` |

## Conventions

- Java 25 and Mojang names: Minecraft 26.1+ is unobfuscated, so the build has
  no mappings or remapping.
- Every package has `@NullMarked` in `package-info.java`. Mark nullable values
  with `org.jspecify.annotations.Nullable`.
- Conventional commits. PRs are squash-merged, and the PR title becomes the
  commit.
