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
  code. Hot paths (tick, render, packet) don't allocate. Cache derived values
  in `enable`. Don't add dependencies beyond Fabric API.
- **Highly customizable.** Every tunable value is an option, and an invalid
  option falls back to its own default.

## Steps

1. **Identity.** Add `new FeatureInfo("<snake_id>", <enabledByDefault>)` to
   `FeatureCatalog.ALL`. The id is also the config file name and the mixin
   subpackage.
2. **Options.** Write a record with a `MapCodec` from
   `RecordCodecBuilder.mapCodec`. Every field is
   `FeatureOptions.option("camelName", codec, default)`. Use bounded codecs
   (`Codec.intRange`, `Codec.floatRange`) for numbers.
3. **Feature.** Implement `Feature<Options>`.
   - `enable(options)` runs once at startup, only when the feature is enabled.
     Register events and store options there.
   - Common code goes in `src/main/java/.../<snake_id>/`. Client-only code goes
     in `src/client/java/.../client/<snake_id>/`.
4. **Register.** Add the feature to `CommonFeatures.ALL` or
   `ClientFeatures.ALL`.
5. **Mixins (only if Fabric API has no event for it).**
   - Common mixins go in `mixin/<snake_id>/` and `combatated.mixins.json`
     (`"mixins"`).
   - Client mixins go in `client/mixin/<snake_id>/` and
     `combatated.client.mixins.json` (`"client"`).
   - `CombatatedMixinPlugin` skips them when the feature is disabled. A mixin in
     a package that isn't a registered feature id fails the launch.
   - Prefer `@Inject`, `@ModifyArg` and `@WrapOperation` over `@Overwrite` and
     `@Redirect`.
6. **Test.**
   - Pure logic gets a JUnit test in `src/test/java`.
   - Run `./gradlew spotlessApply build`.
   - Run `./gradlew :<mc>:runClient`, and check that
     `run/config/combatated/<snake_id>.json` appears with every option and that
     toggling `enabled` works after a restart.
7. **Multiple versions.** If the code differs between Minecraft versions, use
   Stonecutter conditions (`//? if >=26.3 {`). Run `./gradlew build` to build
   every node.
