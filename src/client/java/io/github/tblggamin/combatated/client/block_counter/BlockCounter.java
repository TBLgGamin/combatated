package io.github.tblggamin.combatated.client.block_counter;

import io.github.tblggamin.combatated.client.ui.HudPainter;
import io.github.tblggamin.combatated.feature.Feature;
import io.github.tblggamin.combatated.feature.FeatureCatalog;
import io.github.tblggamin.combatated.feature.FeatureInfo;
import io.github.tblggamin.combatated.feature.FeatureOptions;
import io.github.tblggamin.combatated.feature.Option;
import io.github.tblggamin.combatated.feature.OptionSet;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;

/** Shows the held block stack and the total of that block in the inventory, under the crosshair. */
public final class BlockCounter implements Feature<BlockCounter.Options> {
    /**
     * Options of the block counter.
     *
     * @param handWarnCount held stack count at or below which it turns to the warning color
     * @param handCriticalCount held stack count at or below which it turns to the bad color
     * @param totalWarnCount inventory total at or below which it turns to the warning color
     * @param totalCriticalCount inventory total at or below which it turns to the bad color
     * @param offsetY vertical offset in GUI pixels
     */
    public record Options(
            int handWarnCount, int handCriticalCount, int totalWarnCount, int totalCriticalCount, int offsetY) {}

    public static final Option.IntRange HAND_WARN_COUNT = FeatureOptions.intRange("handWarnCount", 0, 99, 16);
    public static final Option.IntRange HAND_CRITICAL_COUNT = FeatureOptions.intRange("handCriticalCount", 0, 99, 4);
    public static final Option.IntRange TOTAL_WARN_COUNT = FeatureOptions.intRange("totalWarnCount", 0, 2304, 64);
    public static final Option.IntRange TOTAL_CRITICAL_COUNT =
            FeatureOptions.intRange("totalCriticalCount", 0, 2304, 16);
    public static final Option.IntRange OFFSET_Y = FeatureOptions.intRange("offsetY", -1000, 1000, 0);

    public static final OptionSet<Options> OPTIONS = OptionSet.of(
            values -> new Options(
                    values.get(HAND_WARN_COUNT),
                    values.get(HAND_CRITICAL_COUNT),
                    values.get(TOTAL_WARN_COUNT),
                    values.get(TOTAL_CRITICAL_COUNT),
                    values.get(OFFSET_Y)),
            HAND_WARN_COUNT,
            HAND_CRITICAL_COUNT,
            TOTAL_WARN_COUNT,
            TOTAL_CRITICAL_COUNT,
            OFFSET_Y);

    private final HudPainter painter;

    public BlockCounter(HudPainter painter) {
        this.painter = painter;
    }

    @Override
    public FeatureInfo info() {
        return FeatureCatalog.BLOCK_COUNTER;
    }

    @Override
    public OptionSet<Options> options() {
        return OPTIONS;
    }

    @Override
    public void enable(Options options) {
        BlockCounterElement element = new BlockCounterElement(options, painter);
        ClientTickEvents.END_CLIENT_TICK.register(element::tick);
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CROSSHAIR, Identifier.fromNamespaceAndPath("combatated", "block_counter"), element);
    }
}
