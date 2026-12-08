---
name: combatated-feature
description: Use when adding, changing or reviewing a Combatated PvP feature (feature code, options, config file, lang keys, docs), so it stays clean, opinionated, lightweight and highly customizable.
---

# Combatated feature

`AGENTS.md` holds the core values and the hard rules; they are the acceptance
criteria. Hooks into Minecraft code go through the `combatated-mixin` skill.

## Decide first

- **Opinion.** What should the feature do in a real fight? Pick one behavior
  and good defaults. Options are for how much, not for what.
- **Server rules.** Does it show anything about other players that vanilla
  doesn't? Then it needs a line in the README's server rules section.
- **Cost.** What runs per frame or per tick? Compute per tick when the value
  can't change faster (inventory counts), per frame only for what moves.
- **Reuse.** Shared visuals live in `client/ui/`: `Theme` colors (`good`,
  `bad`, `warning`, `text`, `textShadow`, `lineWidth`) instead of new color
  options, `HudPainter` for text, `HotbarLayout` and `CrosshairLayout` for
  positions, `CachedText` for numbers, `ItemIcon` for fixed item icons,
  `HeldBlock` for the hand holding a block. Extend an existing feature when the
  new thing belongs in it (the arrow and held-item slots live in `armor_hud`).

## Steps

1. **Identity.** Add `public static final FeatureInfo <NAME> = new
   FeatureInfo("<snake_id>", <enabledByDefault>, FeatureCategory.<CATEGORY>)`
   to `FeatureCatalog` and list it in `ALL`. The id is the config file name,
   the mixin subpackage and the lang key prefix; the category (`HUD`,
   `COMBAT`, `BUILDING`, `VISUALS`) is the config screen group.
2. **Options.** A plain `Options` record. Each option is a
   `public static final` constant from `FeatureOptions` (`toggle`, `intRange`,
   `floatRange` with a step, `choice` over a `StringRepresentable` enum,
   `color`), collected in
   `public static final OptionSet<Options> OPTIONS = OptionSet.of(values -> new Options(values.get(A), ...), A, ...)`.
   List order is file and screen order. New options go at the end. Bounds live
   in the option, never in feature code. Renaming an option drops the user's
   old value, so do it only when the meaning changes.
3. **Feature class.** `implements Feature<Options>`; `info()` returns the
   catalog constant, `options()` returns `OPTIONS`. `enable(options)` runs once
   at startup, only when enabled: build an immutable runtime object, register
   events (Fabric API events first: `ClientTickEvents`, `HudElementRegistry`,
   `LevelExtractionEvents`, `ClientReceiveMessageEvents`, ...), and store what
   mixins need in static fields. Mixin hooks call `public static` methods on
   the feature class, which are no-ops until `enable` ran.
4. **Register.** `ClientFeatures.all(theme)` (or `CommonFeatures.ALL`). Client
   code goes in `src/client/java/.../client/<snake_id>/`, common code in
   `src/main/java/.../<snake_id>/`, each package with a `package-info.java`
   carrying `@NullMarked`.
5. **Labels.** In `src/main/resources/assets/combatated/lang/en_us.json`:
   `combatated.feature.<id>` and `.tooltip`, `combatated.option.<id>.<name>`
   and `.tooltip`, and `combatated.option.<id>.<name>.<value>` per choice
   value. Title Case labels, one plain sentence per tooltip. The config screen
   is generated from the `OptionSet`; never add a screen.
6. **Docs.** README: the feature table row, the configuration table rows, and
   the server rules line if step "Server rules" applies.
7. **Tests.** Put pure logic (state machines, parsing, math, formatting) in a
   class without Minecraft types where possible and give it a JUnit test in
   `src/test/java`. Tests that need Minecraft types call
   `SharedConstants.tryDetectVersion()` and `Bootstrap.bootStrap()` in
   `@BeforeAll` (see `DeathMessageTest`).
8. **Verify.** `./gradlew spotlessApply`, then `./gradlew spotlessCheck build`
   (two invocations). Then the `combatated-release` skill for a jar to test in
   a launcher, and report which parts only a real client can prove.

## Review checklist

- [ ] Every Minecraft/Fabric name javap-checked on 26.2 and 26.3
- [ ] Nothing allocates per frame or tick; no `ItemStack` created in `enable`
- [ ] Disabled feature: no mixin applied, no event registered
- [ ] Every option in lang file and README; defaults match the code
- [ ] Hidden when it makes no sense (creative, spectator, F1, debug screen, third person for crosshair lines)
