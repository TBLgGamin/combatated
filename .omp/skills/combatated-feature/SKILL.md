---
name: combatated-feature
description: Use when adding, changing or reviewing a Combatated PvP feature (feature code, options, config file, mixins), so it stays clean, opinionated, lightweight and highly customizable.
---

# Combatated feature

Read `AGENTS.md` first. The core values are the acceptance criteria:

- **Clean.** Use one way of doing each thing, with no dead code or TODOs. Error
  Prone, NullAway and `-Werror` must pass.
- **Opinionated.** Choose the behavior and its defaults. Expose the knobs a PvP
  player would actually tune, not every internal constant.
- **Lightweight and fast.** A disabled feature applies no mixins and runs no
  code. Hot paths (tick, render, packet) don't allocate: no `@WrapOperation`
  around calls with primitive arguments (`Operation.call` boxes them), use an
  `@Inject` pair before/after the call instead, and format HUD numbers through
  `CachedText`. Cache derived values in `enable`. Don't add dependencies beyond
  Fabric API (Mod Menu is compile-only and optional).
- **Highly customizable.** Every tunable value is an option, shows up in the
  config file and the config screen, and an invalid option falls back to its
  own default.

## Steps

1. **Identity.** Add a `public static final FeatureInfo <NAME> = new
   FeatureInfo("<snake_id>", <enabledByDefault>, FeatureCategory.<CATEGORY>)` constant to `FeatureCatalog`
   and list it in `FeatureCatalog.ALL`. The category (`HUD`, `COMBAT`,
   `BUILDING`, `VISUALS`) is the config screen group a feature is listed in. The id is also the config file name,
   the mixin subpackage and the lang key prefix. `info()` returns the constant.
2. **Options.** Keep a plain `Options` record. Declare each option as a
   `public static final` constant from the `FeatureOptions` factories
   (`toggle`, `intRange`, `floatRange` with a step, `choice` over a
   `StringRepresentable` enum, `color`), then
   `public static final OptionSet<Options> OPTIONS = OptionSet.of(values -> new Options(values.get(A), ...), A, ...)`.
   The list order is the config file and config screen order. `options()`
   returns `OPTIONS`. Bounds belong in the option, never in feature code.
3. **Labels.** Add to `src/main/resources/assets/combatated/lang/en_us.json`:
   `combatated.feature.<id>` and its `.tooltip`, `combatated.option.<id>.<name>` and its
   `.tooltip`, and `combatated.option.<id>.<name>.<value>` for every choice
   value. The config screen (opened from Mod Menu, built from vanilla widgets
   only) is generated from the `OptionSet`; never add a custom screen.
4. **Feature.** Implement `Feature<Options>`.
   - `enable(options)` runs once at startup, only when the feature is enabled.
     Register events and store options there. Option changes, from the file
     or the screen, apply after a restart.
   - Shared visuals come from `client/ui/`: `Theme` colors (`good`, `bad`,
     `warning`, `text`, `lineWidth`) instead of new color options, `HudPainter`
     for text, `HotbarLayout` for hotbar positions, `CrosshairLayout` for lines
     under the crosshair, `ItemIcon` for fixed item icons.
   - Never create an `ItemStack` in `enable` or a field initializer of
     something built there: features are enabled before item components are
     bound, and the client crashes at launch. The server game test does not run
     client entrypoints, so the build won't catch it.
   - Common code goes in `src/main/java/.../<snake_id>/`. Client-only code goes
     in `src/client/java/.../client/<snake_id>/`.
5. **Register.** Add the feature to `CommonFeatures.ALL` or
   `ClientFeatures.all(theme)`.
6. **Mixins (only if Fabric API has no event for it).**
   - Common mixins go in `mixin/<snake_id>/` and `combatated.mixins.json`
     (`"mixins"`).
   - Client mixins go in `client/mixin/<snake_id>/` and
     `combatated.client.mixins.json` (`"client"`).
   - `CombatatedMixinPlugin` skips them when the feature is disabled. A mixin in
     a package that isn't a registered feature id fails the launch.
   - Prefer `@Inject` and `@ModifyArg` (and `@WrapOperation` off hot paths)
     over `@Overwrite` and `@Redirect`. MixinExtras `@Local(argsOnly = true)`
     reads target arguments without copying the whole signature.
   - `defaultRequire` is 1: check every target and descriptor with `javap` on
     each Minecraft version's jar before writing it.
7. **Test.**
   - Pure logic gets a JUnit test in `src/test/java`.
   - Run `./gradlew spotlessApply`, then `./gradlew spotlessCheck build` as a
     separate invocation (in one invocation Stonecutter can generate sources
     before Spotless rewrites them).
   - Run `./gradlew :<mc>:runClient`, and check that
     `run/config/combatated/<snake_id>.json` appears with every option, the
     feature shows on the Mod Menu config screen, and toggling `enabled` works
     after a restart.
8. **Multiple versions.** If the code differs between Minecraft versions, use
   Stonecutter conditions (`//? if >=26.3 {`) with fully-qualified names
   inside them; never make imports conditional (the formatter reorders them).
   Run `./gradlew build` to build every node.
