<!-- Uncomment once docs/media/combatated-hero.png exists.
<p align="center">
  <img src="docs/media/combatated-hero.png" alt="combatated: HEADLINE" width="100%">
</p>
-->

<h1 align="center">Combatated</h1>

<p align="center">
  <strong>Opinionated PvP features for Fabric. Every feature can be switched off, and every value can be tuned.</strong>
</p>

<p align="center">
  <a href="#quick-start"><strong>Get started</strong></a>
  &middot;
  <a href="https://github.com/TBLgGamin/combatated/releases">Releases</a>
  &middot;
  <a href="https://github.com/TBLgGamin/combatated/issues">Issues</a>
</p>

<p align="center">
  <a href="https://github.com/TBLgGamin/combatated/actions/workflows/ci.yml"><img src="https://github.com/TBLgGamin/combatated/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-6F49B1" alt="License: MIT"></a>
  <img src="https://img.shields.io/badge/minecraft-26.2%20%7C%2026.3-6F49B1" alt="Minecraft 26.2 | 26.3">
  <img src="https://img.shields.io/badge/loader-Fabric-6F49B1" alt="Fabric">
</p>

---

Combatated is one Fabric mod made up of PvP features. Each feature does what
we think is right for PvP, with defaults to match, and you can switch each one
on or off and tune its values in a plain JSON file, for example
_`config/combatated/<feature>.json` → `"enabled": false`_.

A disabled feature costs nothing: its mixins are never applied and its code
never runs. The mod depends only on Fabric API, has no config screen of its
own, and shows up in [Mod Menu](https://modrinth.com/mod/modmenu) like any
other mod.

## Table of contents

- [Features](#features)
- [Quick start](#quick-start)
- [Configuration](#configuration)
- [How it works](#how-it-works)
- [Development](#development)
- [Contributing](#contributing)
- [Security](#security)
- [License](#license)

## Features

- **One mod, many toggles.** Every PvP feature lives in this one jar, and each
  can be switched on or off on its own.
- **Config files, not menus.** Every option is in a JSON file that is created
  with defaults on first launch. An invalid value falls back to its own
  default; the other options are kept.
- **Zero cost when off.** The mixins of a disabled feature are skipped when the
  game starts.
- **Several Minecraft versions from one codebase.** Each supported version is
  built from the same source by Stonecutter.

## Quick start

### Prerequisites

- Minecraft 26.2 or 26.3 with [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or newer
- [Fabric API](https://modrinth.com/mod/fabric-api)
- Java 25

### Installation

Download the jar for your Minecraft version from
[Releases](https://github.com/TBLgGamin/combatated/releases) and put it in
`.minecraft/mods/`, next to Fabric API.

## Configuration

Each feature has a file named `config/combatated/<feature>.json`:

| Key | Default | Purpose |
| --- | --- | --- |
| `enabled` | depends on the feature | Turns the feature on or off. Takes effect after a restart. |
| other keys | depends on the feature | The feature's options. They are created with defaults, and new options are added on update. |

If the file can't be read (broken JSON), the mod logs an error, uses the
defaults and leaves the file alone so you can fix it.

## How it works

Each feature declares an id, whether it is enabled by default, and a codec for
its options. While the game starts, a mixin config plugin reads each feature's
`enabled` flag and skips the mixins under that feature's package when it is
off. Then the entrypoints load each feature's options, write back the complete
file, and enable the features that are on.

```mermaid
flowchart LR
  subgraph launch["Game launch, before Minecraft loads"]
    files["config/combatated/*.json"] --> toggles["FeatureToggles: enabled flags"]
    toggles --> plugin["CombatatedMixinPlugin: skip mixins of disabled features"]
  end
  subgraph init["Mod initialization"]
    toggles --> loader["FeatureLoader: parse options, fill defaults, rewrite file"]
    loader --> enable["Feature.enable(options), enabled features only"]
  end
```

## Development

Requires only Java 17+ to start Gradle. The Gradle daemon downloads JDK 25 and
the run tasks download the JetBrains Runtime 25 on their own.

```sh
git clone https://github.com/TBLgGamin/combatated.git
cd combatated
./gradlew build
```

| Check | Command |
| --- | --- |
| Format | `./gradlew spotlessApply` |
| Fast loop (active version) | `./gradlew :26.3:compileJava :26.3:compileClientJava :26.3:test` |
| Everything CI runs | `./gradlew spotlessCheck build` |
| Client | `./gradlew :26.3:runClient` |
| Publish to Modrinth (dry run without a token) | `./gradlew publishMods` |

- **Lint.** `javac -Xlint:all -Werror`, [Error Prone](https://errorprone.info/)
  and [NullAway](https://github.com/uber/NullAway) (JSpecify `@NullMarked`)
  run on every compile.
- **Format.** [Spotless](https://github.com/diffplug/spotless) with Palantir
  Java Format, ktlint for the Gradle scripts, and Gson for JSON.
- **Tests.** JUnit for pure logic. `runGameTest`, which is part of `check`,
  boots a dedicated server with the mod for every Minecraft version.
- **Hot reload.** Run `runClient` in debug from IntelliJ, edit, then
  Build › Recompile (Ctrl+Shift+F9). The run tasks use the JetBrains Runtime
  with `-XX:+AllowEnhancedClassRedefinition` and the Mixin agent, so you can
  add methods and fields and edit mixins without a restart. Press F3+T to
  reload assets.
- **Versions.** [Stonecutter](https://stonecutter.kikugie.dev/) builds `src/`
  for every version in `settings.gradle.kts`. Pins for each version live in
  `versions/<mc>/gradle.properties`, and build tooling lives in
  `gradle/libs.versions.toml`, which Dependabot updates.
- **CI.** GitHub Actions runs `spotlessCheck build` on every push and pull
  request and uploads the jars.
- **Publishing.** Set `publish.modrinth` in `gradle.properties` and
  `MODRINTH_TOKEN` in the environment, then run `./gradlew publishMods`.

```text
src/main/java/…/feature/   feature framework (toggles, options, loader)
src/main/java/…/mixin/     common mixins, one package per feature + the gating plugin
src/client/java/…/client/  client-only features and mixins
src/test/java/             JUnit tests
versions/<mc>/             per-Minecraft-version dependency pins
```

[AGENTS.md](AGENTS.md) covers the core values, the conventions, and how to add
a feature.

## Contributing

Issues and pull requests are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md)
and the [Code of Conduct](CODE_OF_CONDUCT.md) first.

## Security

Report vulnerabilities privately, as described in [SECURITY.md](SECURITY.md).

## License

[MIT](LICENSE)
