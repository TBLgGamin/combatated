package io.github.tblggamin.combatated.client.stats_hud;

import com.mojang.blaze3d.platform.InputConstants;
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
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.Nullable;

/** Own FPS, measured ping and clicks per second. */
public final class StatsHud implements Feature<StatsHud.Options> {
    public enum Corner implements StringRepresentable {
        TOP_LEFT("top_left", false, false),
        TOP_RIGHT("top_right", true, false),
        BOTTOM_LEFT("bottom_left", false, true),
        BOTTOM_RIGHT("bottom_right", true, true);

        private final String serializedName;
        private final boolean right;
        private final boolean bottom;

        Corner(String serializedName, boolean right, boolean bottom) {
            this.serializedName = serializedName;
            this.right = right;
            this.bottom = bottom;
        }

        boolean right() {
            return right;
        }

        boolean bottom() {
            return bottom;
        }

        @Override
        public String getSerializedName() {
            return serializedName;
        }
    }

    public record Options(
            boolean showFps,
            boolean showPing,
            boolean showCps,
            Corner corner,
            int pingIntervalSeconds,
            int pingWarnMs,
            int pingBadMs) {}

    public static final Option.Toggle SHOW_FPS = FeatureOptions.toggle("showFps", true);
    public static final Option.Toggle SHOW_PING = FeatureOptions.toggle("showPing", true);
    public static final Option.Toggle SHOW_CPS = FeatureOptions.toggle("showCps", true);
    public static final Option.Choice<Corner> CORNER = FeatureOptions.choice("corner", Corner.class, Corner.TOP_LEFT);
    public static final Option.IntRange PING_INTERVAL_SECONDS =
            FeatureOptions.intRange("pingIntervalSeconds", 1, 60, 1);
    public static final Option.IntRange PING_WARN_MS = FeatureOptions.intRange("pingWarnMs", 0, 10000, 80);
    public static final Option.IntRange PING_BAD_MS = FeatureOptions.intRange("pingBadMs", 0, 10000, 150);

    public static final OptionSet<Options> OPTIONS = OptionSet.of(
            values -> new Options(
                    values.get(SHOW_FPS),
                    values.get(SHOW_PING),
                    values.get(SHOW_CPS),
                    values.get(CORNER),
                    values.get(PING_INTERVAL_SECONDS),
                    values.get(PING_WARN_MS),
                    values.get(PING_BAD_MS)),
            SHOW_FPS,
            SHOW_PING,
            SHOW_CPS,
            CORNER,
            PING_INTERVAL_SECONDS,
            PING_WARN_MS,
            PING_BAD_MS);

    private static @Nullable StatsHudElement active;

    private final HudPainter painter;

    public StatsHud(HudPainter painter) {
        this.painter = painter;
    }

    @Override
    public FeatureInfo info() {
        return FeatureCatalog.STATS_HUD;
    }

    @Override
    public OptionSet<Options> options() {
        return OPTIONS;
    }

    @Override
    public void enable(Options options) {
        StatsHudElement element = new StatsHudElement(options, painter);
        active = element;
        ClientTickEvents.END_CLIENT_TICK.register(element::tick);
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("combatated", "stats_hud"), element);
    }

    /** Called by the key mapping mixin for every physical key or mouse button press. */
    public static void onKeyClick(InputConstants.Key key) {
        StatsHudElement element = active;
        if (element != null) {
            element.onKeyClick(key);
        }
    }

    /** Called by the packet listener mixin for every pong, which may be off the client thread. */
    public static void onPong(long sentAtMillis) {
        StatsHudElement element = active;
        if (element != null) {
            element.onPong(sentAtMillis);
        }
    }
}
