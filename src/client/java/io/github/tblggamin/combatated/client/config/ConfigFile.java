package io.github.tblggamin.combatated.client.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import io.github.tblggamin.combatated.client.ui.Theme;
import io.github.tblggamin.combatated.feature.Feature;
import io.github.tblggamin.combatated.feature.FeatureInfo;
import io.github.tblggamin.combatated.feature.FeatureToggles;
import io.github.tblggamin.combatated.feature.Option;
import io.github.tblggamin.combatated.feature.OptionSet;
import io.github.tblggamin.combatated.feature.OptionValues;
import io.github.tblggamin.combatated.feature.OptionsFile;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * One config file as the config screens edit it: read when the screens open, written when a screen closes after a
 * change. A file that cannot be read is never written, so the user can fix it.
 */
final class ConfigFile {
    private final String id;
    private final Path path;
    private final OptionSet<?> options;
    private final boolean hasEnabled;
    private final boolean readable;
    private final OptionValues values;
    private boolean enabled;
    private boolean changed;

    private ConfigFile(String id, Path path, OptionSet<?> options, @Nullable FeatureInfo feature) {
        this.id = id;
        this.path = path;
        this.options = options;
        hasEnabled = feature != null;
        Optional<JsonObject> stored = OptionsFile.read(path);
        readable = stored.isPresent();
        JsonObject json = stored.orElseGet(JsonObject::new);
        values = options.read(json);
        if (feature != null) {
            enabled = (json.get("enabled") instanceof JsonPrimitive flag && flag.isBoolean())
                    ? flag.getAsBoolean()
                    : feature.enabledByDefault();
        }
    }

    /** The file of a feature: its {@code enabled} flag followed by its options. */
    static ConfigFile feature(Feature<?> feature, FeatureToggles toggles) {
        FeatureInfo info = feature.info();
        return new ConfigFile(info.id(), toggles.file(info), feature.options(), info);
    }

    /** The theme file: options only, shared by every feature. */
    static ConfigFile theme(FeatureToggles toggles) {
        return new ConfigFile("theme", Theme.file(toggles.directory()), Theme.OPTIONS, null);
    }

    /** Translation key of the file's name; its description is the same key plus {@code .tooltip}. */
    String key() {
        return "combatated.feature." + id;
    }

    /**
     * Translation key of an option's name. Its description is the same key plus {@code .tooltip}, and the name of one
     * of its values is the same key plus {@code .} and the serialized value.
     */
    String key(Option<?> option) {
        return "combatated.option." + id + "." + option.name();
    }

    /** Whether the file could be read. Nothing can be edited in a file that cannot. */
    boolean readable() {
        return readable;
    }

    /** Whether the file starts with an {@code enabled} flag: features do, the theme does not. */
    boolean hasEnabled() {
        return hasEnabled;
    }

    boolean enabled() {
        return enabled;
    }

    void setEnabled(boolean enabled) {
        this.enabled = enabled;
        changed = true;
    }

    List<Option<?>> options() {
        return options.options();
    }

    <A> A get(Option<A> option) {
        return values.get(option);
    }

    <A> void set(Option<A> option, A value) {
        values.set(option, value);
        changed = true;
    }

    /** Writes the file if something changed. */
    void save() {
        if (!changed || !readable) {
            return;
        }
        JsonObject header = new JsonObject();
        if (hasEnabled) {
            header.addProperty("enabled", enabled);
        }
        OptionsFile.save(path, options, header, values);
        changed = false;
    }
}
