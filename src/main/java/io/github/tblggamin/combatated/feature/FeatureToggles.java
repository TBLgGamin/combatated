package io.github.tblggamin.combatated.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads the {@code enabled} flag of each feature, once per launch. The mixin plugin and the feature loader share this
 * so mixins and features always agree; changing a flag takes effect after a restart.
 *
 * <p>Runs before Minecraft is loaded: only Gson and the JDK are allowed here.
 */
public final class FeatureToggles {
    private static final Logger LOGGER = LoggerFactory.getLogger("combatated");

    private final Path directory;
    private final Map<String, Boolean> cache = new ConcurrentHashMap<>();

    public FeatureToggles(Path directory) {
        this.directory = directory;
    }

    public static FeatureToggles global() {
        return Global.INSTANCE;
    }

    public Path directory() {
        return directory;
    }

    public Path file(FeatureInfo feature) {
        return directory.resolve(feature.id() + ".json");
    }

    public boolean isEnabled(FeatureInfo feature) {
        return cache.computeIfAbsent(feature.id(), id -> read(feature));
    }

    private boolean read(FeatureInfo feature) {
        Path file = file(feature);
        if (!Files.exists(file)) {
            return feature.enabledByDefault();
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            JsonElement root = JsonParser.parseReader(reader);
            if (root.isJsonObject()
                    && root.getAsJsonObject().get("enabled") instanceof JsonPrimitive flag
                    && flag.isBoolean()) {
                return flag.getAsBoolean();
            }
            LOGGER.warn("{}: \"enabled\" is not true or false, using the default", file);
        } catch (IOException | JsonParseException e) {
            LOGGER.error("{}: unreadable, using the default for \"enabled\"", file, e);
        }
        return feature.enabledByDefault();
    }

    private static final class Global {
        static final FeatureToggles INSTANCE =
                new FeatureToggles(FabricLoader.getInstance().getConfigDir().resolve("combatated"));
    }
}
