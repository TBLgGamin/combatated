package io.github.tblggamin.combatated.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Optional;

/** Building blocks for feature option codecs. */
public final class FeatureOptions {
    private FeatureOptions() {}

    /**
     * An option field. A missing or invalid value decodes to {@code defaultValue}; encoding always writes the value, so
     * every option shows up in the config file. ({@code optionalFieldOf} would leave defaults out.)
     */
    public static <A> MapCodec<A> option(String name, Codec<A> codec, A defaultValue) {
        return codec.lenientOptionalFieldOf(name).xmap(value -> value.orElse(defaultValue), Optional::of);
    }
}
