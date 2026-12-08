package io.github.tblggamin.combatated.feature;

import com.mojang.serialization.MapCodec;

/**
 * A toggleable feature with typed options.
 *
 * <p>Options are stored next to the {@code enabled} flag in {@code config/combatated/<id>.json}. Build the codec from
 * {@link FeatureOptions#option} fields so every option is written to the file, and a missing or invalid value falls
 * back to its own default.
 *
 * @param <C> the options record
 */
public interface Feature<C> {
    FeatureInfo info();

    MapCodec<C> options();

    /** Called once at startup, only when the feature is enabled. */
    void enable(C options);
}
