package io.github.tblggamin.combatated.feature;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** A JSON options file, kept complete on disk: header properties followed by every option of an {@link OptionSet}. */
public final class OptionsFile {
    private static final Logger LOGGER = LoggerFactory.getLogger("combatated");
    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private OptionsFile() {}

    /**
     * Reads the options, filling in defaults, and rewrites the file when it is missing or differs from its normalized
     * form. An unreadable file is left untouched so the user can fix it.
     */
    public static <C> Optional<C> load(Path file, OptionSet<C> options, JsonObject header) {
        Optional<JsonObject> stored = read(file);
        if (stored.isEmpty()) {
            return Optional.empty();
        }
        OptionValues values = options.read(stored.get());
        JsonObject normalized = withHeader(header, options.write(values));
        if (!normalized.equals(stored.get())) {
            write(file, normalized);
        }
        return Optional.of(options.create(values));
    }

    /** Writes {@code header} followed by every option. */
    public static <C> void save(Path file, OptionSet<C> options, JsonObject header, OptionValues values) {
        write(file, withHeader(header, options.write(values)));
    }

    /** The stored object, an empty object when the file is missing, or empty when it is unreadable. */
    public static Optional<JsonObject> read(Path file) {
        if (!Files.exists(file)) {
            return Optional.of(new JsonObject());
        }
        try {
            JsonElement root = JsonParser.parseString(Files.readString(file));
            if (root.isJsonObject()) {
                return Optional.of(root.getAsJsonObject());
            }
            LOGGER.error("{}: expected a JSON object", file);
        } catch (IOException | JsonParseException e) {
            LOGGER.error("{}: unreadable", file, e);
        }
        return Optional.empty();
    }

    private static JsonObject withHeader(JsonObject header, JsonObject options) {
        JsonObject result = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : header.entrySet()) {
            result.add(entry.getKey(), entry.getValue());
        }
        for (Map.Entry<String, JsonElement> entry : options.entrySet()) {
            result.add(entry.getKey(), entry.getValue());
        }
        return result;
    }

    private static void write(Path file, JsonObject json) {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(json) + "\n");
        } catch (IOException e) {
            LOGGER.error("{}: could not write", file, e);
        }
    }
}
