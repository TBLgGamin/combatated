package io.github.tblggamin.combatated.feature;

/**
 * A toggleable feature with typed options.
 *
 * <p>Options are stored next to the {@code enabled} flag in {@code config/combatated/<id>.json}. Every option of the
 * {@link OptionSet} is written to the file and listed on the config screen, and a missing or invalid value falls back
 * to its own default.
 *
 * @param <C> the options record
 */
public interface Feature<C> {
    FeatureInfo info();

    OptionSet<C> options();

    /** Called once at startup, only when the feature is enabled. */
    void enable(C options);
}
