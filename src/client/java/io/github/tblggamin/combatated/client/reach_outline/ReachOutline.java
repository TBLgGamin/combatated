package io.github.tblggamin.combatated.client.reach_outline;

import io.github.tblggamin.combatated.client.ui.Theme;
import io.github.tblggamin.combatated.feature.Feature;
import io.github.tblggamin.combatated.feature.FeatureCatalog;
import io.github.tblggamin.combatated.feature.FeatureInfo;
import io.github.tblggamin.combatated.feature.FeatureOptions;
import io.github.tblggamin.combatated.feature.Option;
import io.github.tblggamin.combatated.feature.OptionSet;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

/**
 * A line box around the hitbox of other players: the parts of its edges you can hit right now in one color, the parts
 * out of your reach in another.
 */
public final class ReachOutline implements Feature<ReachOutline.Options> {
    /**
     * Options of the reach outline.
     *
     * @param maxDistance blocks beyond which a player gets no outline
     * @param showOutOfReach whether the parts of the outline out of reach are drawn too
     */
    public record Options(float maxDistance, boolean showOutOfReach) {}

    public static final Option.FloatRange MAX_DISTANCE =
            FeatureOptions.floatRange("maxDistance", 3.0F, 64.0F, 1.0F, 8.0F);
    public static final Option.Toggle SHOW_OUT_OF_REACH = FeatureOptions.toggle("showOutOfReach", true);

    public static final OptionSet<Options> OPTIONS = OptionSet.of(
            values -> new Options(values.get(MAX_DISTANCE), values.get(SHOW_OUT_OF_REACH)),
            MAX_DISTANCE,
            SHOW_OUT_OF_REACH);

    private final Theme theme;

    public ReachOutline(Theme theme) {
        this.theme = theme;
    }

    @Override
    public FeatureInfo info() {
        return FeatureCatalog.REACH_OUTLINE;
    }

    @Override
    public OptionSet<Options> options() {
        return OPTIONS;
    }

    @Override
    public void enable(Options options) {
        ReachLines lines = new ReachLines(options, theme);
        LevelExtractionEvents.END_EXTRACTION.register(lines::extract);
        LevelRenderEvents.COLLECT_SUBMITS.register(lines::submit);
    }
}
