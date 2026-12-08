package io.github.tblggamin.combatated.feature;

import net.minecraft.util.StringRepresentable;

/** Factories for feature options. */
public final class FeatureOptions {
    private FeatureOptions() {}

    public static Option.Toggle toggle(String name, boolean defaultValue) {
        return new Option.Toggle(name, defaultValue);
    }

    public static Option.IntRange intRange(String name, int min, int max, int defaultValue) {
        return new Option.IntRange(name, min, max, defaultValue);
    }

    public static Option.FloatRange floatRange(String name, float min, float max, float step, float defaultValue) {
        return new Option.FloatRange(name, min, max, step, defaultValue);
    }

    public static <E extends Enum<E> & StringRepresentable> Option.Choice<E> choice(
            String name, Class<E> type, E defaultValue) {
        return new Option.Choice<>(name, type, defaultValue);
    }

    public static Option.Color color(String name, int defaultValue) {
        return new Option.Color(name, defaultValue);
    }
}
