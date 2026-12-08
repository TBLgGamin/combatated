package io.github.tblggamin.combatated.client.ui;

import com.google.gson.JsonObject;
import io.github.tblggamin.combatated.feature.FeatureOptions;
import io.github.tblggamin.combatated.feature.Option;
import io.github.tblggamin.combatated.feature.OptionSet;
import io.github.tblggamin.combatated.feature.OptionsFile;
import java.nio.file.Path;

/**
 * Colors and line style shared by every feature, stored in {@code config/combatated/theme.json}.
 *
 * @param good positive state: a hit lands, a block can be placed, low ping
 * @param bad negative state: a shield blocks, a block cannot be placed, almost broken
 * @param warning in between: running low, cooldowns
 * @param text neutral HUD text
 * @param textShadow whether HUD text has the vanilla drop shadow
 * @param lineWidth multiplier on vanilla's outline width
 */
public record Theme(int good, int bad, int warning, int text, boolean textShadow, float lineWidth) {
    public static final Option.Color GOOD = FeatureOptions.color("good", 0xFF55FF55);
    public static final Option.Color BAD = FeatureOptions.color("bad", 0xFFFF5555);
    public static final Option.Color WARNING = FeatureOptions.color("warning", 0xFFFFFF55);
    public static final Option.Color TEXT = FeatureOptions.color("text", 0xFFFFFFFF);
    public static final Option.Toggle TEXT_SHADOW = FeatureOptions.toggle("textShadow", true);
    public static final Option.FloatRange LINE_WIDTH = FeatureOptions.floatRange("lineWidth", 0.5F, 4.0F, 0.25F, 1.0F);

    public static final OptionSet<Theme> OPTIONS = OptionSet.of(
            values -> new Theme(
                    values.get(GOOD),
                    values.get(BAD),
                    values.get(WARNING),
                    values.get(TEXT),
                    values.get(TEXT_SHADOW),
                    values.get(LINE_WIDTH)),
            GOOD,
            BAD,
            WARNING,
            TEXT,
            TEXT_SHADOW,
            LINE_WIDTH);

    public Theme {
        // GUI text with alpha 0 is invisible.
        good |= 0xFF000000;
        bad |= 0xFF000000;
        warning |= 0xFF000000;
        text |= 0xFF000000;
    }

    /** The theme file inside the config {@code directory}. */
    public static Path file(Path directory) {
        return directory.resolve("theme.json");
    }

    public static Theme load(Path directory) {
        return OptionsFile.load(file(directory), OPTIONS, new JsonObject())
                .orElseGet(() -> OPTIONS.create(OPTIONS.defaults()));
    }

    /** {@code bad} at or below {@code criticalAtOrBelow}, {@code warning} at or below {@code warnAtOrBelow}. */
    public int lowIsBad(int value, int warnAtOrBelow, int criticalAtOrBelow) {
        if (value <= criticalAtOrBelow) {
            return bad;
        }
        return value <= warnAtOrBelow ? warning : text;
    }
}
