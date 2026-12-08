<p align="center">
  <img src="https://raw.githubusercontent.com/TBLgGamin/combatated/main/docs/media/combatated-logo-dark.png" alt="Combatated" width="480">
</p>

<p align="center">
  <strong>Opinionated PvP features for Fabric. Every feature can be switched off, and every value can be tuned.</strong>
</p>

<p align="center">
  <a href="#quick-start"><strong>Get started</strong></a>
  &middot;
  <a href="#features">Features</a>
  &middot;
  <a href="https://modrinth.com/mod/combatated">Modrinth</a>
  &middot;
  <a href="https://github.com/TBLgGamin/combatated/releases">Releases</a>
  &middot;
  <a href="https://github.com/TBLgGamin/combatated/issues">Issues</a>
</p>

<p align="center">
  <a href="https://github.com/TBLgGamin/combatated/actions/workflows/ci.yml"><img src="https://github.com/TBLgGamin/combatated/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://github.com/TBLgGamin/combatated/blob/main/LICENSE"><img src="https://img.shields.io/badge/license-MIT-6F49B1" alt="License: MIT"></a>
  <img src="https://img.shields.io/badge/minecraft-26.2%20%7C%2026.3-6F49B1" alt="Minecraft 26.2 | 26.3">
  <img src="https://img.shields.io/badge/loader-Fabric-6F49B1" alt="Fabric">
</p>

---

<p align="center">
  <img src="https://raw.githubusercontent.com/TBLgGamin/combatated/main/docs/media/screenshots/combo_counter.png" alt="A jump-crit landing on an opponent on a Skywars island, with the rainbow combo counter under the crosshair" width="100%">
</p>

Combatated is one client-side Fabric mod made up of small PvP features: an
armor and arrow HUD, a block counter for bridging, a combo counter, cooldown
timers, a shield indicator, a placement outline and more. Each feature does
what we think is right for PvP, with defaults to match, and you can switch
each one on or off and tune its values in a config screen that looks like the
vanilla options screens, or in plain JSON, for example
_`config/combatated/block_counter.json` → `"handWarnCount": 8`_.

Everything it draws uses vanilla's own item icons, durability bars, fonts and
outlines, so it looks like part of the game. A disabled feature costs nothing:
its mixins are never applied and its code never runs. The mod needs only
Fabric API; the config screen opens from
[Mod Menu](https://modrinth.com/mod/modmenu), which is optional.

## Table of contents

- [Features](#features)
- [Quick start](#quick-start)
- [Usage](#usage)
- [Configuration](#configuration)
- [Server rules](#server-rules)
- [How it works](#how-it-works)
- [Development](#development)
- [Contributing](#contributing)
- [Security](#security)
- [License](#license)

## Features

<table>
  <tr>
    <td width="50%"><img src="https://raw.githubusercontent.com/TBLgGamin/combatated/main/docs/media/screenshots/armor_hud.png" alt="Armor HUD next to the hotbar during a fight"></td>
    <td width="50%"><img src="https://raw.githubusercontent.com/TBLgGamin/combatated/main/docs/media/screenshots/placement_outline-bridging.png" alt="Green placement outline while bridging over the void"></td>
  </tr>
  <tr>
    <td><b>Armor HUD.</b> Your armor, the weapon in your hand and your arrows next to the hotbar, with vanilla durability bars and the durability left above each piece. It turns yellow, then red, as a piece wears out.</td>
    <td><b>Placement outline.</b> While you bridge, the outline of the block you aim at turns green when your block will go there and red when vanilla would refuse, decided by the game's own placement rules.</td>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/TBLgGamin/combatated/main/docs/media/screenshots/block_counter.png" alt="Block counter under the crosshair while bridging"></td>
    <td><img src="https://raw.githubusercontent.com/TBLgGamin/combatated/main/docs/media/screenshots/shield_indicator-blocking.png" alt="Red box around an opponent's raised shield"></td>
  </tr>
  <tr>
    <td><b>Block counter.</b> <code>in hand / in inventory</code> under the crosshair, each number with its own colors, so you know when to switch slots and when to restock.</td>
    <td><b>Shield indicator.</b> A box around opponents' shields: green while your hits land, red once the shield really blocks, after vanilla's quarter-second raise delay.</td>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/TBLgGamin/combatated/main/docs/media/screenshots/cooldown_timers.png" alt="Ender pearl cooldown on the hotbar slot right after a throw"></td>
    <td><img src="https://raw.githubusercontent.com/TBLgGamin/combatated/main/docs/media/screenshots/stats_hud.png" alt="FPS, CPS and kills/deaths in the corner during a fight"></td>
  </tr>
  <tr>
    <td><b>Cooldown timers.</b> The seconds left on ender pearls, wind charges and other items on cooldown, right on their hotbar slot.</td>
    <td><b>Stats HUD.</b> FPS, ping, clicks per second, and kills, deaths and K/D since you joined.</td>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/TBLgGamin/combatated/main/docs/media/screenshots/low_shield_fire.png" alt="Lowered shield and fire overlay while burning"></td>
    <td><img src="https://raw.githubusercontent.com/TBLgGamin/combatated/main/docs/media/screenshots/menu-screen.png" alt="The config screen, in vanilla style"></td>
  </tr>
  <tr>
    <td><b>Low shield and fire.</b> Your first-person shield and the burning overlay sit lower, so you see more of the fight.</td>
    <td><b>Vanilla-style settings.</b> Every feature and option in a config screen built from the game's own widgets, grouped by category.</td>
  </tr>
</table>

Above, the <b>combo counter</b>: the hits you land in a row, in rainbow text
under the crosshair.

- **One mod, many toggles.** Every feature lives in this one jar and can be
  switched on or off on its own.
- **One look.** Colors, text shadow and line width come from one shared theme,
  so every feature changes color together.
- **Settings that keep working.** Every option is in a JSON file created with
  defaults on first launch and in the config screen. An invalid value falls
  back to its own default; the other options are kept.
- **Zero cost when off.** The mixins of a disabled feature are skipped when the
  game starts, and HUD numbers are only reformatted when they change.

### All features

| Feature | Id | What it does |
| --- | --- | --- |
| Armor HUD | `armor_hud` | Your four armor pieces and the weapon or tool in your hand as item icons with the vanilla durability bar, in a row next to the hotbar, with the remaining durability (or percentage) above each one. At the outer end, the arrows in your inventory, shown when you have arrows or carry a bow or crossbow. Hidden in creative and spectator. |
| Shield indicator | `shield_indicator` | A line box around other players' shields: green while a hit lands, red once the shield really blocks (after vanilla's 0.25 s raise delay). Hidden behind walls. |
| Placement outline | `placement_outline` | While you hold a block, the targeted block's outline turns green when right-clicking would place your block against it and red when vanilla's placement rules would refuse. |
| Cooldown timers | `cooldown_timers` | Seconds left on hotbar and offhand items that are on cooldown (ender pearls, chorus fruit, wind charges), in tenths for the last seconds. |
| Block counter | `block_counter` | `in hand / in inventory` for the held block under the crosshair, each number colored by its own thresholds. Hidden in creative. |
| Combo counter | `combo_counter` | The number of hits you landed in a row on players and mobs, in larger text with a rainbow shimmer, under the block counter. Ends when you take damage or after 3 seconds without a hit. |
| Stats HUD | `stats_hud` | Your FPS, measured ping, clicks per second (attack and use) and kills, deaths and K/D since you joined, in a corner of the screen. Kills are read from the server's death messages. Hidden while the debug screen is open. |
| Low shield and fire | `low_shield_fire` | Draws the first-person shield and the burning overlay lower, so they cover less of the screen. |
| Reach outline | `reach_outline` | A line box around other players' hitboxes: the parts within your attack reach are green, the rest red. Hidden behind walls. See [server rules](#server-rules). |

## Quick start

### Prerequisites

- Minecraft 26.2 or 26.3 with [Fabric Loader](https://fabricmc.net/use/) 0.20.1 or newer
- [Fabric API](https://modrinth.com/mod/fabric-api)
- Java 25
- Optional: [Mod Menu](https://modrinth.com/mod/modmenu) for the config screen

### Installation

Install it from [Modrinth](https://modrinth.com/mod/combatated) (in the Modrinth
App: search for Combatated), or download the jar for your Minecraft version from
[Releases](https://github.com/TBLgGamin/combatated/releases):

| Minecraft | Jar |
| --- | --- |
| 26.3 | `combatated-<version>+26.3.jar` |
| 26.2 | `combatated-<version>+26.2.jar` |

Put it in `.minecraft/mods/` (in a launcher such as the Modrinth App: the
instance's `mods` folder), next to Fabric API, and start the game. Every
feature is on by default.

### Uninstall

Delete the jar. The settings live in `config/combatated/`; delete that folder
to remove them too.

## Usage

### Config screen

With Mod Menu installed: Mods → Combatated → Configure.

| Screen | What it does |
| --- | --- |
| Main | One button per category (HUD, Combat, Building, Visuals) and a Theme button at the bottom. |
| Category | One row per feature in the category: an on/off button and an Options button. |
| Feature | Enabled, then every option of the feature: on/off buttons, cycle buttons for choices, sliders for numbers. |
| Theme | The shared colors as `#RRGGBB` text boxes (invalid text turns red and isn't saved), text shadow and line width. |

Changes are written to the same JSON files and apply after a restart.

### Testing the shield indicator alone

The shield indicator only outlines other players' shields. To see it without a
second player, set `"showOwn": true` in `shield_indicator.json`, restart, hold
a shield and press F5.

## Configuration

Every file is in `config/combatated/`. A feature's file holds `enabled`
followed by its options, and is created with defaults on first launch. If a
file can't be read (broken JSON), the mod logs an error, uses the defaults and
leaves the file alone so you can fix it.

### Theme (`theme.json`)

| Key | Default | Purpose |
| --- | --- | --- |
| `good` | `#55FF55` | Hit lands, block can be placed, in reach, low ping |
| `bad` | `#FF5555` | Shield blocks, block can't be placed, out of reach, almost broken |
| `warning` | `#FFFF55` | Running low, cooldowns, medium ping |
| `text` | `#FFFFFF` | Neutral HUD text |
| `textShadow` | `true` | Vanilla drop shadow on HUD text |
| `lineWidth` | `1.0` | Multiplier on vanilla's outline width (0.5 to 4) |

### Features

| File | Key | Default | Purpose |
| --- | --- | --- | --- |
| `armor_hud.json` | `text` | `durability` | Text above each piece: `durability`, `percent` or `none` |
| | `side` | `main_hand` | Hotbar side: `main_hand` or `off_hand` |
| | `warnPercent` | `25` | Durability percentage at or below which the text turns yellow |
| | `criticalPercent` | `10` | Same, red |
| | `offsetX`, `offsetY` | `0` | Position offset in GUI pixels |
| | `showArrows` | `true` | Show the arrow count at the outer end of the row |
| | `showHeldItem` | `true` | Show the held weapon or tool at the inner end of the row |
| | `arrowWarnCount` | `16` | Arrow count at or below which it turns yellow |
| | `arrowCriticalCount` | `4` | Same, red |
| `shield_indicator.json` | `showOwn` | `false` | Also outline your own shield in third person |
| | `maxDistance` | `32` | Blocks beyond which shields get no box |
| `placement_outline.json` | `opacity` | `1.0` | Opacity of the colored outline (0.1 to 1) |
| `cooldown_timers.json` | `decimalsBelow` | `3.0` | Seconds below which the timer shows tenths; `0` shows whole seconds only |
| `block_counter.json` | `handWarnCount` | `16` | Held stack count at or below which the left number turns yellow |
| | `handCriticalCount` | `4` | Same, red |
| | `totalWarnCount` | `64` | Inventory total at or below which the right number turns yellow |
| | `totalCriticalCount` | `16` | Same, red |
| | `offsetY` | `0` | Vertical offset in GUI pixels |
| `combo_counter.json` | `showFrom` | `1` | Combo at which the counter appears |
| | `resetSeconds` | `3.0` | Seconds without a hit after which the combo ends |
| | `offsetY` | `0` | Vertical offset in GUI pixels |
| `stats_hud.json` | `showFps`, `showPing`, `showCps` | `true` | Which lines are shown |
| | `corner` | `top_left` | `top_left`, `top_right`, `bottom_left` or `bottom_right` |
| | `pingIntervalSeconds` | `1` | How often a ping packet is sent on servers |
| | `pingWarnMs` | `80` | Ping at or above which the line turns yellow |
| | `pingBadMs` | `150` | Same, red |
| | `showKd` | `true` | Show kills, deaths and K/D since you joined |
| `low_shield_fire.json` | `shieldOffset` | `0.2` | How far the first-person shield moves down; `0` keeps vanilla |
| | `fireOffset` | `0.3` | How far the burning overlay moves down; `0` keeps vanilla |
| `reach_outline.json` | `maxDistance` | `8` | Players farther away than this get no box |
| | `showOutOfReach` | `true` | Also draw the parts out of reach; off draws only the green parts |

Every feature file also has `enabled` (default `true`).

## Server rules

Server rules on client mods differ. Everything here only reads what your
client already knows, but some features show information about other players:

| Feature | Note |
| --- | --- |
| `reach_outline` | Hypixel disallows mods that indicate "when you can hit them". Turn it off there. |
| `shield_indicator` | Shows when another player's shield starts blocking, which the same Hypixel rule may cover. |
| `placement_outline` | Only colors the outline; it doesn't change placement. Some servers ban placement assists, so check. |

The HUD features only show your own information. When in doubt, ask the
server's staff.

## How it works

Each feature declares an id, whether it is enabled by default, and an
`OptionSet`: the list of its options with their defaults and bounds. While the
game starts, a mixin config plugin reads each feature's `enabled` flag and
skips the mixins under that feature's package when it is off. Then the client
entrypoint loads the shared theme and every feature's options, writes back the
complete files, and enables the features that are on. The config screen is
generated from the same option lists.

Outlines are drawn with vanilla's depth-tested line renderer, so they are
hidden behind blocks like the block outline. The placement outline runs
vanilla's own placement checks once per tick and targeted face.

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
| Git hooks (once per clone) | `git config core.hooksPath .githooks` |
| Format | `./gradlew spotlessApply` |
| Fast loop (active version) | `./gradlew :26.3:compileJava :26.3:compileClientJava :26.3:test` |
| Everything CI runs | `./gradlew spotlessCheck build` |
| Client | `./gradlew :26.3:runClient` |
| Dedicated server (for multiplayer tests) | `./gradlew :26.3:runServer` |
| Screenshots (opens a game window per feature) | `./gradlew :26.3:screenshots`, or `-Pscenes=reach_outline,menu` for some |
| Modrinth page text (after README changes) | `./gradlew modrinthReadme` |
| Publish to Modrinth (dry run without a token) | `./gradlew publishMods` |

The jars end up in `versions/<mc>/build/libs/`. The screenshots in
`docs/media/screenshots/` are shot by a real client on a generated Skywars map
against a [Carpet](https://modrinth.com/mod/carpet) bot; every scene is one
entry in `src/gametest/.../Scenes.java`, and each picture is shot with only its
own feature enabled.

- **Lint.** `javac -Xlint:all -Werror`, [Error Prone](https://errorprone.info/)
  and [NullAway](https://github.com/uber/NullAway) (JSpecify `@NullMarked`)
  run on every compile.
- **Format.** [Spotless](https://github.com/diffplug/spotless) with Palantir
  Java Format, ktlint for the Gradle scripts, and Gson for JSON. Run
  `spotlessApply` on its own before `build`.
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
- **Releases.** Push a tag such as `v0.2.0` (`git tag v0.2.0 && git push origin v0.2.0`).
  The release workflow builds both Minecraft versions with that version, creates
  the GitHub release with generated notes and the jars, publishes the jars to
  [Modrinth](https://modrinth.com/mod/combatated) with those notes as the
  changelog (needs the `MODRINTH_TOKEN` repository secret), and marks the new
  Modrinth versions client-only. `publishMods` also uploads
  `README.modrinth.md` as the project page; run `./gradlew modrinthReadme`
  after README changes.

```text
src/main/java/…/feature/        feature framework (toggles, option model, loader)
src/main/java/…/mixin/          common mixins, one package per feature + the gating plugin
src/client/java/…/client/<id>/  client features
src/client/java/…/client/ui/    shared theme and HUD drawing
src/client/java/…/client/config config screen opened from Mod Menu
src/client/java/…/client/mixin/ client mixins, one package per feature
src/test/java/                  JUnit tests
versions/<mc>/                  per-Minecraft-version dependency pins
```

[AGENTS.md](https://github.com/TBLgGamin/combatated/blob/main/AGENTS.md) covers the core values, the conventions, and how to add
a feature.

## Contributing

Issues and pull requests are welcome. Read [CONTRIBUTING.md](https://github.com/TBLgGamin/combatated/blob/main/CONTRIBUTING.md)
and the [Code of Conduct](https://github.com/TBLgGamin/combatated/blob/main/CODE_OF_CONDUCT.md) first.

## Security

Report vulnerabilities privately, as described in [SECURITY.md](https://github.com/TBLgGamin/combatated/blob/main/SECURITY.md).

## License

[MIT](https://github.com/TBLgGamin/combatated/blob/main/LICENSE)
