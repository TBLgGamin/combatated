---
name: combatated-screenshots
description: Use when adding, changing or reshooting Combatated's README and Modrinth screenshots (dev-only client game test with a Carpet bot on a generated Skywars map).
---

# Combatated screenshots

The harness lives in `src/gametest/java/io/github/tblggamin/combatated/gametest/`
and never ships: it is a Fabric client game test with Carpet and Mod Menu on its
classpath only.

| File | Holds |
| --- | --- |
| `Scenes.java` | Every picture: one `Scene.of(name, steps...)` entry, plus shared gear and spots |
| `Steps.java` | The building blocks: `gear`, `player(Spot)`, `opponent(Spot, Gear)`, `opponentDoes("<carpet action>")`, `attack(n)`, `critical()`, `click(n)`, `use()`, `holdUse()`, `hold(key)`, `select(slot)`, `look`, `screen`, `clickButton`, `commands`, `waitTicks` |
| `Arena.java` | The Skywars map: middle island with lava ring and towers, ring of tree islands; seeded, so every run is identical |
| `Stage.java` | Runs commands as the player, resets the player and bot before every scene |
| `ScreenshotTest.java` | World creation, window size 1920x1080, GUI scale 3, runs the selected scenes |

## Naming decides what is enabled

A scene's name is `<group>` or `<group>-<variant>`. The group is the id of the
one feature the picture shows (`shield_indicator-blocking`), or `menu` for the
config screen with defaults. `./gradlew :26.3:screenshots` starts one client
per group with only that feature enabled (it writes `{"enabled": ...}` for every
feature id in `FeatureCatalog` into that client's config dir), so no other
feature leaks into a picture. The build reads groups and feature ids from the
sources: adding a scene needs no Gradle change.

## Add or change a picture

1. Add or edit the `Scene.of(...)` entry. Every scene starts from a reset:
   player at `HOME` on the middle island, inventory cleared, no bot.
2. Make it an action shot: the opponent acts (`attack continuous`,
   `use continuous`, `move right`), and the shot is taken right after a
   `critical()` or `click(1)` so the swing, hurt flash and particles show.
3. Reshoot only it: `./gradlew :26.3:screenshots "-Pscenes=<name>"` (quote the
   argument in PowerShell when it has commas).
4. Look at the PNG in `docs/media/screenshots/` before committing: the feature
   must be clearly visible, no tooltip or toast over it, nothing of another
   feature.

## Gotchas

- Simulated mouse presses only grab the mouse in an unfocused window; clicks go
  through `KeyMapping.click` with the key bound to attack (see `Steps`).
- Buttons inside option lists are invisible to the test API's
  `clickScreenButton`; use `Steps.clickButton`.
- Hits need the target in reach: knockback pushes the bot away, so chase with
  `hold(keyUp)` + `hold(keySprint)` for several hits.
- Positions are on the arena grid: islands' top is `Arena.TOP`, players stand on
  `Stage.FLOOR_Y`. Mind which block a coordinate is in (`-13.65` is block `-14`).
