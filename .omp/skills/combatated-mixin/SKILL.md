---
name: combatated-mixin
description: Use when a Combatated feature needs to hook Minecraft code (mixins, accessors, invokers, packet handlers, renderers), to find the target with javap and write an injection that applies on every supported Minecraft version.
---

# Combatated mixin

Minecraft 26.x is unobfuscated: classes and methods have their Mojang names,
there are no sources, and the build has no mappings. Read the bytecode.

## 1. Look for an event first

Fabric API covers ticks, HUD elements (`HudElementRegistry`, `VanillaHudElements`),
level rendering (`LevelExtractionEvents`, `RenderStateDataKey` on render
states), chat (`ClientReceiveMessageEvents`), connections
(`ClientPlayConnectionEvents`) and more. List an API jar's classes with
`unzip -l` on the jar under `~/.gradle/caches` (`fd -e jar fabric-rendering-v1 ~/.gradle/caches`).

## 2. Read the target on both versions

```sh
JAVAP=~/.gradle/jdks/eclipse_adoptium-25-amd64-windows.2/bin/javap.exe   # any JDK 25 javap
MC=~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft
for v in 26.2 26.3; do
  $JAVAP -p -c -cp $MC/minecraft-clientonly-deobf/$v/minecraft-clientonly-deobf-$v.jar \
    net.minecraft.client.renderer.LevelRenderer | sed -n '/submitBlockOutline(/,/^$/p'
done
```

Common classes (items, entities, packets) are in `minecraft-common-deobf`.
Check: the method exists with the same descriptor, the invoke you target has
the same ordinal, and which arguments are locals versus parameters. Classes
move between versions (26.2 `ItemInHandRenderer` became 26.3
`FirstPersonHandsAndItemsRenderer`). Constants: entity types are in
`EntityTypes`, items in `Items`, tags in `ItemTags`.

## 3. Pick the injector

| Need | Use |
| --- | --- |
| Run code at a point | `@Inject` (`HEAD`, `TAIL`, `INVOKE` with `shift = AFTER`) |
| Wrap a call on a hot path | Two `@Inject`s, before and after the `INVOKE` |
| Change one argument of a call | `@ModifyArg` with the full-argument handler form (handler takes every argument of the call, returns the one it changes) |
| Read a target's arguments | MixinExtras `@Local(argsOnly = true) Type name` |
| Wrap a rare call | `@WrapOperation` (it boxes primitives on every call) |
| Private field or method | `@Accessor` / `@Invoker` interface named `combatated$...` |

Never `@Overwrite` or `@Redirect`. Packet handlers: inject at `TAIL` (or after
`PacketUtils.ensureRunningOnSameThread`); `HEAD` also runs once on the network
thread. Handler names start with `combatated$`. Unused handler parameters
start with `unused`. `UnusedMethod` exempts `@Inject`, `@ModifyArg` and
`@WrapOperation` handlers; add other annotations to the exemption list in
`build.gradle.kts` when you use them.

## 4. Register and gate

Put the mixin in `client/mixin/<feature_id>/` (or `mixin/<feature_id>/`) and
list it in `combatated.client.mixins.json` (`"client"`) or
`combatated.mixins.json`. The package name is how `CombatatedMixinPlugin`
skips it for a disabled feature; a package that isn't a feature id fails the
launch. Keep the hook body to one call into the feature class.

## 5. Versions differ?

Wrap the differing part in Stonecutter conditions with fully-qualified names:

```java
//? if >=26.3 {
@Mixin(net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer.class)
//?} else
/*@Mixin(net.minecraft.client.renderer.ItemInHandRenderer.class)*/
```

See `client/mixin/low_shield_fire/FirstPersonItemMixin.java`. Build both
versions; the generated 26.2 sources are in
`versions/26.2/build/generated/stonecutter/`.

## 6. Prove it

The build compiles the mixin but never applies client mixins. Say so, and ask
for (or, when allowed, run) a client launch: a wrong target fails at class
load with `InvalidInjectionException` in the log.
