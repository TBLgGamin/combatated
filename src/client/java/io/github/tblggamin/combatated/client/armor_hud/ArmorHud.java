package io.github.tblggamin.combatated.client.armor_hud;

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

/** The four armor pieces and an arrow counter as item icons in a row next to the hotbar. */
public final class ArmorHud implements Feature<ArmorHud.Options> {
    /** What is written above each armor icon. */
    public enum Text implements StringRepresentable {
        DURABILITY("durability"),
        PERCENT("percent"),
        NONE("none");

        private final String name;

        Text(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /** The hotbar side the armor row sits on. */
    public enum Side implements StringRepresentable {
        MAIN_HAND("main_hand"),
        OFF_HAND("off_hand");

        private final String name;

        Side(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public record Options(
            Text text,
            Side side,
            int warnPercent,
            int criticalPercent,
            int offsetX,
            int offsetY,
            boolean showArrows,
            int arrowWarnCount,
            int arrowCriticalCount,
            boolean showHeldItem) {}

    public static final Option.Choice<Text> TEXT = FeatureOptions.choice("text", Text.class, Text.DURABILITY);
    public static final Option.Choice<Side> SIDE = FeatureOptions.choice("side", Side.class, Side.MAIN_HAND);
    public static final Option.IntRange WARN_PERCENT = FeatureOptions.intRange("warnPercent", 0, 100, 25);
    public static final Option.IntRange CRITICAL_PERCENT = FeatureOptions.intRange("criticalPercent", 0, 100, 10);
    public static final Option.IntRange OFFSET_X = FeatureOptions.intRange("offsetX", -1000, 1000, 0);
    public static final Option.IntRange OFFSET_Y = FeatureOptions.intRange("offsetY", -1000, 1000, 0);
    public static final Option.Toggle SHOW_ARROWS = FeatureOptions.toggle("showArrows", true);
    public static final Option.IntRange ARROW_WARN_COUNT = FeatureOptions.intRange("arrowWarnCount", 0, 2304, 16);
    public static final Option.IntRange ARROW_CRITICAL_COUNT =
            FeatureOptions.intRange("arrowCriticalCount", 0, 2304, 4);
    public static final Option.Toggle SHOW_HELD_ITEM = FeatureOptions.toggle("showHeldItem", true);

    public static final OptionSet<Options> OPTIONS = OptionSet.of(
            values -> new Options(
                    values.get(TEXT),
                    values.get(SIDE),
                    values.get(WARN_PERCENT),
                    values.get(CRITICAL_PERCENT),
                    values.get(OFFSET_X),
                    values.get(OFFSET_Y),
                    values.get(SHOW_ARROWS),
                    values.get(ARROW_WARN_COUNT),
                    values.get(ARROW_CRITICAL_COUNT),
                    values.get(SHOW_HELD_ITEM)),
            TEXT,
            SIDE,
            WARN_PERCENT,
            CRITICAL_PERCENT,
            OFFSET_X,
            OFFSET_Y,
            SHOW_ARROWS,
            ARROW_WARN_COUNT,
            ARROW_CRITICAL_COUNT,
            SHOW_HELD_ITEM);

    private final HudPainter painter;

    public ArmorHud(HudPainter painter) {
        this.painter = painter;
    }

    @Override
    public FeatureInfo info() {
        return FeatureCatalog.ARMOR_HUD;
    }

    @Override
    public OptionSet<Options> options() {
        return OPTIONS;
    }

    @Override
    public void enable(Options options) {
        ArmorHudElement element = new ArmorHudElement(options, painter);
        if (options.showArrows()) {
            ClientTickEvents.END_CLIENT_TICK.register(element::tick);
        }
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR, Identifier.fromNamespaceAndPath("combatated", "armor_hud"), element);
    }
}
