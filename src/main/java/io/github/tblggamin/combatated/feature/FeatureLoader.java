package io.github.tblggamin.combatated.feature;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loads the options of enabled features and enables them. */
public final class FeatureLoader {
    private static final Logger LOGGER = LoggerFactory.getLogger("combatated");
    private static final Gson GSON =
            new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final FeatureToggles toggles;

    public FeatureLoader(FeatureToggles toggles) {
        this.toggles = toggles;
    }

    /** Writes every feature's config file, so all options are discoverable, and enables the enabled ones. */
    public void enableAll(List<? extends Feature<?>> features) {
        for (Feature<?> feature : features) {
            if (FeatureCatalog.byId(feature.info().id()).isEmpty()) {
                throw new IllegalStateException(
                        "Feature " + feature.info().id() + " is not registered in FeatureCatalog");
            }
            enable(feature);
        }
    }

    private <C> void enable(Feature<C> feature) {
        Optional<C> options = load(feature);
        if (!toggles.isEnabled(feature.info())) {
            return;
        }
        if (options.isPresent()) {
            feature.enable(options.get());
        } else {
            LOGGER.error(
                    "Feature {} not enabled: its options could not be read",
                    feature.info().id());
        }
    }

    /**
     * Reads the feature's options, filling in defaults, and rewrites the file when it is missing or lacks options. An
     * unreadable file is left untouched so the user can fix it.
     */
    <C> Optional<C> load(Feature<C> feature) {
        Path file = toggles.file(feature.info());
        Optional<JsonObject> stored = read(file);
        if (stored.isEmpty()) {
            return Optional.empty();
        }
        Optional<C> options = feature.options()
                .codec()
                .parse(JsonOps.INSTANCE, stored.get())
                .resultOrPartial(error -> LOGGER.error("{}: {}", file, error));
        options.ifPresent(value -> write(file, stored.get(), normalized(feature, value)));
        return options;
    }

    /** The stored object, an empty object when the file is missing, or empty when it is unreadable. */
    private static Optional<JsonObject> read(Path file) {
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

    private <C> JsonObject normalized(Feature<C> feature, C options) {
        JsonObject result = new JsonObject();
        result.addProperty("enabled", toggles.isEnabled(feature.info()));
        JsonElement encoded = feature.options()
                .codec()
                .encodeStart(JsonOps.INSTANCE, options)
                .getOrThrow(error -> new IllegalStateException(feature.info().id() + ": " + error));
        for (Map.Entry<String, JsonElement> entry : encoded.getAsJsonObject().entrySet()) {
            result.add(entry.getKey(), entry.getValue());
        }
        return result;
    }

    private static void write(Path file, JsonObject stored, JsonObject normalized) {
        if (normalized.equals(stored)) {
            return;
        }
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(normalized) + "\n");
        } catch (IOException e) {
            LOGGER.error("{}: could not write", file, e);
        }
    }
}
