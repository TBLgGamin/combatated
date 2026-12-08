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

## Layout

| Path | What |
| --- | --- |
| `src/main/java/.../feature/` | Feature framework: `Feature`, `FeatureInfo`, `FeatureCategory`, `FeatureCatalog`, `FeatureToggles`, `FeatureLoader`, and the option model `Option`, `OptionSet`, `OptionsFile` |
| `src/main/java/.../mixin/` | Common mixins, one subpackage per feature, plus `CombatatedMixinPlugin` |
| `src/main/java/.../<feature>/` | Common (both sides) feature code |
| `src/client/java/.../client/` | Client-only code; Loom's split source sets stop it leaking into the server |
| `src/client/java/.../client/<feature>/` | One package per client feature |
| `src/client/java/.../client/ui/` | Shared visuals: `Theme` (`config/combatated/theme.json`), `HudPainter`, `HotbarLayout`, `CachedText` |
| `src/client/java/.../client/config/` | Config screen opened from Mod Menu; it is generated from every feature's options, so it needs no code per feature |
| `src/client/java/.../client/mixin/<feature>/` | Client mixins |
| `src/test/java/` | JUnit tests for logic that runs without a game |
| `versions/<mc>/gradle.properties` | Per-Minecraft-version dependency pins (Stonecutter node) |
| `gradle/libs.versions.toml` | Build tooling versions (Dependabot updates these) |
| `stonecutter.gradle.kts` | Active Minecraft version and Spotless config |
| `build.gradle.kts` | Build for one Minecraft version; runs once per node |

## Adding a feature

Use the `combatated-feature` skill (`.omp/skills/combatated-feature/SKILL.md`).
In short:

1. Add a `FeatureInfo` constant (id, default, `FeatureCategory`) to
   `FeatureCatalog` and list it in `ALL`.
2. Implement `Feature<Options>`. Declare each option as an `Option` constant
   from the `FeatureOptions` factories and collect them in an `OptionSet`,
   which builds the `Options` record.
3. Register it in `CommonFeatures.ALL` or `ClientFeatures.all(theme)`.
4. Put its mixins in `mixin/<feature_id>/` or `client/mixin/<feature_id>/`,
   and list them in the mixin config.

The config file is `config/combatated/<feature_id>.json`. It holds `enabled`
plus the options, and is written with defaults on first launch. Toggling
`enabled` takes effect after a restart, because that is when mixins are
applied.

The config screen groups the features by `FeatureCategory` and lists every
option of each `OptionSet`. It needs lang keys in `src/main/resources/assets/combatated/lang/en_us.json`:
`combatated.feature.<id>` and its `.tooltip`, and `combatated.option.<id>.<name>`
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

Switch the active version before you edit code for another version. Never edit
`versions/*/src`, because Stonecutter generates it.

## Commands

| Task | Command |
| --- | --- |
| Format | `./gradlew spotlessApply` |
| Everything CI runs | `./gradlew spotlessCheck build` |
| Client with hotswap | `./gradlew :26.3:runClient` in debug, then Build › Recompile (Ctrl+Shift+F9) |
| Dedicated server | `./gradlew :26.3:runServer` |
| Publish dry run | `./gradlew publishMods` |

## Conventions

- Java 25 and Mojang names: Minecraft 26.1+ is unobfuscated, so the build has
  no mappings or remapping.
- Every package has `@NullMarked` in `package-info.java`. Mark nullable values
  with `org.jspecify.annotations.Nullable`.
- Conventional commits. PRs are squash-merged, and the PR title becomes the
  commit.
