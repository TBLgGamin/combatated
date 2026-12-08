package io.github.tblggamin.combatated.client.combo_counter;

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
import org.jspecify.annotations.Nullable;

/** Counts the hits you land in a row, on players and mobs, under the block counter. */
public final class ComboCounter implements Feature<ComboCounter.Options> {
    /**
     * Options of the combo counter.
     *
     * @param showFrom combo from which the counter is shown
     * @param resetSeconds seconds without a landed hit after which the combo ends
     * @param offsetY vertical offset in GUI pixels
     */
    public record Options(int showFrom, float resetSeconds, int offsetY) {}

    public static final Option.IntRange SHOW_FROM = FeatureOptions.intRange("showFrom", 1, 10, 1);
    public static final Option.FloatRange RESET_SECONDS =
            FeatureOptions.floatRange("resetSeconds", 1.0F, 10.0F, 0.5F, 3.0F);
    public static final Option.IntRange OFFSET_Y = FeatureOptions.intRange("offsetY", -1000, 1000, 0);

    public static final OptionSet<Options> OPTIONS = OptionSet.of(
            values -> new Options(values.get(SHOW_FROM), values.get(RESET_SECONDS), values.get(OFFSET_Y)),
            SHOW_FROM,
            RESET_SECONDS,
            OFFSET_Y);

    private static @Nullable ComboCounterElement active;

    private final HudPainter painter;

    public ComboCounter(HudPainter painter) {
        this.painter = painter;
    }

    @Override
    public FeatureInfo info() {
        return FeatureCatalog.COMBO_COUNTER;
    }

    @Override
    public OptionSet<Options> options() {
        return OPTIONS;
    }

    @Override
    public void enable(Options options) {
        ComboCounterElement element = new ComboCounterElement(options, painter);
        active = element;
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CROSSHAIR, Identifier.fromNamespaceAndPath("combatated", "combo_counter"), element);
    }

    /** Called by the packet listener mixin for every damage event, on the client thread. */
    public static void onDamage(int entityId, int causeId) {
        ComboCounterElement element = active;
        if (element != null) {
            element.onDamage(entityId, causeId);
        }
    }
}
