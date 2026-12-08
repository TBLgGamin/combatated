package io.github.tblggamin.combatated.feature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FeatureLoaderTest {
    record Options(int range, boolean sound) {}

    static final class TestFeature implements Feature<Options> {
        static final Option.IntRange RANGE = FeatureOptions.intRange("range", 1, 10, 3);
        static final Option.Toggle SOUND = FeatureOptions.toggle("sound", true);
        static final OptionSet<Options> OPTIONS =
                OptionSet.of(values -> new Options(values.get(RANGE), values.get(SOUND)), RANGE, SOUND);

        private final FeatureInfo info;

        TestFeature(boolean enabledByDefault) {
            info = new FeatureInfo("test_feature", enabledByDefault, FeatureCategory.HUD);
        }

        @Override
        public FeatureInfo info() {
            return info;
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

    private JsonObject readConfig() throws IOException {
        return JsonParser.parseString(Files.readString(dir.resolve("test_feature.json")))
                .getAsJsonObject();
    }

    @Test
    void missingFileIsCreatedWithDefaults() throws IOException {
        Optional<Options> options = new FeatureLoader(new FeatureToggles(dir)).load(new TestFeature(false));

        assertEquals(Optional.of(new Options(3, true)), options);
        JsonObject written = readConfig();
        assertFalse(written.get("enabled").getAsBoolean());
        assertEquals(3, written.get("range").getAsInt());
    }

    @Test
    void invalidValueFallsBackToItsDefaultAndKeepsTheRest() throws IOException {
        Files.writeString(dir.resolve("test_feature.json"), "{\"enabled\": false, \"range\": 99, \"sound\": false}");

        Optional<Options> options = new FeatureLoader(new FeatureToggles(dir)).load(new TestFeature(true));

        assertEquals(Optional.of(new Options(3, false)), options);
        assertFalse(readConfig().get("enabled").getAsBoolean());
    }

    @Test
    void unreadableFileIsLeftForTheUserToFix() throws IOException {
        Path file = dir.resolve("test_feature.json");
        Files.writeString(file, "{ broken");

        Optional<Options> options = new FeatureLoader(new FeatureToggles(dir)).load(new TestFeature(true));

        assertTrue(options.isEmpty());
        assertEquals("{ broken", Files.readString(file));
    }

    @Test
    void togglesFallBackToTheDefaultWhenEnabledIsNotABoolean() throws IOException {
        Files.writeString(dir.resolve("test_feature.json"), "{\"enabled\": \"yes\"}");

        assertTrue(new FeatureToggles(dir).isEnabled(new FeatureInfo("test_feature", true, FeatureCategory.HUD)));
        assertFalse(new FeatureToggles(dir).isEnabled(new FeatureInfo("test_feature", false, FeatureCategory.HUD)));
    }
}
