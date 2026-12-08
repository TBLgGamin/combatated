package io.github.tblggamin.combatated.feature;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * The options of a feature, in config file order, and how to turn their values into the feature's options record. The
 * single source for the config file and the config screen.
 *
 * @param <C> the options record
 */
public final class OptionSet<C> {
    private final List<Option<?>> options;
    private final Function<OptionValues, C> factory;

    private OptionSet(List<Option<?>> options, Function<OptionValues, C> factory) {
        Set<String> names = new HashSet<>();
        for (Option<?> option : options) {
            if (!names.add(option.name())) {
                throw new IllegalArgumentException("Duplicate option: " + option.name());
            }
        }
        this.options = options;
        this.factory = factory;
    }

    public static <C> OptionSet<C> of(Function<OptionValues, C> factory, Option<?>... options) {
        return new OptionSet<>(List.of(options), factory);
    }

    public List<Option<?>> options() {
        return options;
    }

    public OptionValues defaults() {
        return new OptionValues(options);
    }

    public C create(OptionValues values) {
        return factory.apply(values);
    }

    /** The values stored in {@code json}; a missing or invalid value falls back to its own default. */
    public OptionValues read(JsonObject json) {
        OptionValues values = defaults();
        for (Option<?> option : options) {
            readInto(values, option, json.get(option.name()));
        }
        return values;
    }

    /** Every option, in order, as config file properties. */
    public JsonObject write(OptionValues values) {
        JsonObject json = new JsonObject();
        for (Option<?> option : options) {
            json.add(option.name(), encode(values, option));
        }
        return json;
    }

    private static <A> void readInto(OptionValues values, Option<A> option, JsonElement element) {
        if (element != null) {
            option.codec().parse(JsonOps.INSTANCE, element).result().ifPresent(value -> values.set(option, value));
        }
    }

    private static <A> JsonElement encode(OptionValues values, Option<A> option) {
        return option.codec()
                .encodeStart(JsonOps.INSTANCE, values.get(option))
                .getOrThrow(error -> new IllegalStateException(option.name() + ": " + error));
    }
}
