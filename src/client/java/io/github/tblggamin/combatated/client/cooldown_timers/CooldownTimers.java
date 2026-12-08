package io.github.tblggamin.combatated.client.cooldown_timers;

import io.github.tblggamin.combatated.client.ui.HudPainter;
import io.github.tblggamin.combatated.feature.Feature;
import io.github.tblggamin.combatated.feature.FeatureCatalog;
import io.github.tblggamin.combatated.feature.FeatureInfo;
import io.github.tblggamin.combatated.feature.FeatureOptions;
import io.github.tblggamin.combatated.feature.Option;
import io.github.tblggamin.combatated.feature.OptionSet;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

/** Seconds left on hotbar and offhand items that are on cooldown. */
public final class CooldownTimers implements Feature<CooldownTimers.Options> {
    /**
     * Options of the cooldown timers.
     *
     * @param decimalsBelow seconds below which the timer shows tenths; 0 means whole seconds only
     */
    public record Options(float decimalsBelow) {}

    public static final Option.FloatRange DECIMALS_BELOW =
            FeatureOptions.floatRange("decimalsBelow", 0.0F, 60.0F, 0.5F, 3.0F);

    public static final OptionSet<Options> OPTIONS =
            OptionSet.of(values -> new Options(values.get(DECIMALS_BELOW)), DECIMALS_BELOW);

    private final HudPainter painter;

    public CooldownTimers(HudPainter painter) {
        this.painter = painter;
    }

    @Override
    public FeatureInfo info() {
        return FeatureCatalog.COOLDOWN_TIMERS;
    }

    @Override
    public OptionSet<Options> options() {
        return OPTIONS;
    }

    @Override
    public void enable(Options options) {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath("combatated", "cooldown_timers"),
                new CooldownTimersElement(options, painter));
    }
}
