package io.github.tblggamin.combatated.client.placement_outline;

import io.github.tblggamin.combatated.client.ui.Theme;
import io.github.tblggamin.combatated.feature.Feature;
import io.github.tblggamin.combatated.feature.FeatureCatalog;
import io.github.tblggamin.combatated.feature.FeatureInfo;
import io.github.tblggamin.combatated.feature.FeatureOptions;
import io.github.tblggamin.combatated.feature.Option;
import io.github.tblggamin.combatated.feature.OptionSet;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;

/** Recolors the targeted block's outline by whether the held block can be placed against it. */
public final class PlacementOutline implements Feature<PlacementOutline.Options> {
    // 26.3 draws outlines with alpha 255 in the solid phase; staying below keeps vanilla's order against translucent
    // blocks.
    private static final int MAX_ALPHA = 254;

    /**
     * Options of the placement outline.
     *
     * @param opacity opacity of the outline
     */
    public record Options(float opacity) {}

    /**
     * How the targeted block is outlined while a block is held.
     *
     * @param color color of the outline
     */
    public record Target(int color) {}

    public static final Option.FloatRange OPACITY = FeatureOptions.floatRange("opacity", 0.1F, 1.0F, 0.05F, 1.0F);

    public static final OptionSet<Options> OPTIONS = OptionSet.of(values -> new Options(values.get(OPACITY)), OPACITY);

    /** Carries the {@link Target} from the block outline extraction to the level renderer mixin. */
    public static final RenderStateDataKey<Target> TARGET =
            RenderStateDataKey.create(() -> "combatated:placement_outline");

    /** Multiplier on vanilla's outline width, set from the theme when the feature is enabled. */
    public static float lineScale = 1.0F;

    private final Theme theme;

    public PlacementOutline(Theme theme) {
        this.theme = theme;
    }

    @Override
    public FeatureInfo info() {
        return FeatureCatalog.PLACEMENT_OUTLINE;
    }

    @Override
    public OptionSet<Options> options() {
        return OPTIONS;
    }

    @Override
    public void enable(Options options) {
        lineScale = theme.lineWidth();
        LevelExtractionEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register(new TargetResolver(
                withOpacity(theme.good(), options.opacity()), withOpacity(theme.bad(), options.opacity())));
    }

    /** The RGB of {@code argb} with the alpha of {@code opacity}, kept below 255. */
    static int withOpacity(int argb, float opacity) {
        int alpha = Math.min(MAX_ALPHA, Math.round(opacity * 255.0F));
        return (alpha << 24) | (argb & 0xFFFFFF);
    }
}
