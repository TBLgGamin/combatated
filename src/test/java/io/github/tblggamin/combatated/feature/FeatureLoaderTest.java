package io.github.tblggamin.combatated.feature;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FeatureLoaderTest {
    record Options(int range, boolean sound) {}

    static final class TestFeature implements Feature<Options> {
        static final MapCodec<Options> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                        FeatureOptions.option("range", Codec.intRange(1, 10), 3).forGetter(Options::range),
                        FeatureOptions.option("sound", Codec.BOOL, true).forGetter(Options::sound))
                .apply(i, Options::new));

        private final FeatureInfo info;

        TestFeature(boolean enabledByDefault) {
            info = new FeatureInfo("test_feature", enabledByDefault);
        }

        @Override
        public FeatureInfo info() {
            return info;
        }

        @Override
        public MapCodec<Options> options() {
            return CODEC;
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

        assertTrue(new FeatureToggles(dir).isEnabled(new FeatureInfo("test_feature", true)));
        assertFalse(new FeatureToggles(dir).isEnabled(new FeatureInfo("test_feature", false)));
    }
}
