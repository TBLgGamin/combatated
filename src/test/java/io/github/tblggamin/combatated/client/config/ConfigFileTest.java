package io.github.tblggamin.combatated.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.tblggamin.combatated.client.ui.Theme;
import io.github.tblggamin.combatated.feature.Feature;
import io.github.tblggamin.combatated.feature.FeatureCategory;
import io.github.tblggamin.combatated.feature.FeatureInfo;
import io.github.tblggamin.combatated.feature.FeatureOptions;
import io.github.tblggamin.combatated.feature.FeatureToggles;
import io.github.tblggamin.combatated.feature.Option;
import io.github.tblggamin.combatated.feature.OptionSet;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigFileTest {
    record Options(int range, boolean sound) {}

    static final class TestFeature implements Feature<Options> {
        static final Option.IntRange RANGE = FeatureOptions.intRange("range", 1, 10, 3);
        static final Option.Toggle SOUND = FeatureOptions.toggle("sound", true);
        static final OptionSet<Options> OPTIONS =
                OptionSet.of(values -> new Options(values.get(RANGE), values.get(SOUND)), RANGE, SOUND);

        @Override
        public FeatureInfo info() {
            return new FeatureInfo("test_feature", true, FeatureCategory.HUD);
        }

        @Override
        public OptionSet<Options> options() {
            return OPTIONS;
        }

        @Override
        public void enable(Options options) {}
    }

    @TempDir
    Path dir;

    private ConfigFile open() {
        return ConfigFile.feature(new TestFeature(), new FeatureToggles(dir));
    }

    private Path path() {
        return dir.resolve("test_feature.json");
    }

    @Test
    void readsTheEnabledFlagAndTheValues() throws IOException {
        Files.writeString(path(), "{\"enabled\": false, \"range\": 7}");

        ConfigFile file = open();

        assertTrue(file.readable());
        assertFalse(file.enabled());
        assertEquals(7, file.get(TestFeature.RANGE));
        assertTrue(file.get(TestFeature.SOUND));
    }

    @Test
    void missingFileHasTheDefaultsAndIsNotCreatedByOpeningIt() {
        ConfigFile file = open();
        file.save();

        assertTrue(file.enabled());
        assertEquals(3, file.get(TestFeature.RANGE));
        assertFalse(Files.exists(path()));
    }

    @Test
    void enabledFallsBackToTheDefaultWhenItIsNotABoolean() throws IOException {
        Files.writeString(path(), "{\"enabled\": \"yes\"}");

        assertTrue(open().enabled());
    }

    @Test
    void savesTheEnabledFlagBeforeTheOptions() throws IOException {
        ConfigFile file = open();
        file.setEnabled(false);
        file.set(TestFeature.RANGE, 9);
        file.save();

        JsonObject saved = JsonParser.parseString(Files.readString(path())).getAsJsonObject();
        assertEquals(List.of("enabled", "range", "sound"), new ArrayList<>(saved.keySet()));
        assertFalse(saved.get("enabled").getAsBoolean());
        assertEquals(9, saved.get("range").getAsInt());
        assertTrue(saved.get("sound").getAsBoolean());
    }

    @Test
    void unchangedFileIsLeftAsItIs() throws IOException {
        String stored = "{\"enabled\":true,\"range\":4}";
        Files.writeString(path(), stored);

        open().save();

        assertEquals(stored, Files.readString(path()));
    }

    @Test
    void unreadableFileIsNeverWritten() throws IOException {
        Files.writeString(path(), "{ broken");
        ConfigFile file = open();

        file.set(TestFeature.RANGE, 9);
        file.save();

        assertFalse(file.readable());
        assertEquals("{ broken", Files.readString(path()));
    }

    @Test
    void keysFollowTheFileId() {
        ConfigFile file = open();
        ConfigFile theme = ConfigFile.theme(new FeatureToggles(dir));

        assertEquals("combatated.feature.test_feature", file.key());
        assertEquals("combatated.option.test_feature.range", file.key(TestFeature.RANGE));
        assertFalse(theme.hasEnabled());
        assertEquals("combatated.option.theme.good", theme.key(Theme.GOOD));
    }
}
