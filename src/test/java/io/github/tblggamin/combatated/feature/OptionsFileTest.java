package io.github.tblggamin.combatated.feature;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OptionsFileTest {
    record Options(int range, boolean sound) {}

    static final Option.IntRange RANGE = FeatureOptions.intRange("range", 1, 10, 3);
    static final Option.Toggle SOUND = FeatureOptions.toggle("sound", true);
    static final OptionSet<Options> OPTIONS =
            OptionSet.of(values -> new Options(values.get(RANGE), values.get(SOUND)), RANGE, SOUND);

    @TempDir
    Path dir;

    @Test
    void missingFileIsCreatedWithOnlyTheOptions() throws IOException {
        Path file = dir.resolve("theme.json");

        Optional<Options> options = OptionsFile.load(file, OPTIONS, new JsonObject());

        assertEquals(Optional.of(new Options(3, true)), options);
        JsonObject written = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        assertEquals(Set.of("range", "sound"), written.keySet());
    }

    @Test
    void invalidValueFallsBackToItsDefault() throws IOException {
        Path file = dir.resolve("theme.json");
        Files.writeString(file, "{\"range\": 99}");

        assertEquals(Optional.of(new Options(3, true)), OptionsFile.load(file, OPTIONS, new JsonObject()));
    }
}
