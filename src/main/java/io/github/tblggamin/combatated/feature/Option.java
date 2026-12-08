package io.github.tblggamin.combatated.feature;

import com.mojang.serialization.Codec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;

/**
 * One option of a feature: its key in the config file, its default, and the range of valid values. The kind tells the
 * config screen which widget edits it. Create options with the factories in {@link FeatureOptions}.
 *
 * @param <A> the value type
 */
public sealed interface Option<A> {
    /** The key in the config file, lowerCamelCase. */
    String name();

    A defaultValue();

    Codec<A> codec();

    /** On or off. */
    record Toggle(String name, Boolean defaultValue) implements Option<Boolean> {
        @Override
        public Codec<Boolean> codec() {
            return Codec.BOOL;
        }
    }

    /** A whole number from {@code min} to {@code max}, inclusive. */
    record IntRange(String name, int min, int max, Integer defaultValue) implements Option<Integer> {
        @Override
        public Codec<Integer> codec() {
            return Codec.intRange(min, max);
        }
    }

    /** A number from {@code min} to {@code max}, inclusive, edited in multiples of {@code step}. */
    record FloatRange(String name, float min, float max, float step, Float defaultValue) implements Option<Float> {
        @Override
        public Codec<Float> codec() {
            return Codec.floatRange(min, max);
        }
    }

    /** One constant of an enum, stored by its serialized name. */
    record Choice<E extends Enum<E> & StringRepresentable>(String name, Class<E> type, E defaultValue)
            implements Option<E> {
        @Override
        public Codec<E> codec() {
            return StringRepresentable.fromEnum(type::getEnumConstants);
        }
    }

    /** An opaque RGB color, stored as {@code "#RRGGBB"}. */
    record Color(String name, Integer defaultValue) implements Option<Integer> {
        @Override
        public Codec<Integer> codec() {
            return ExtraCodecs.STRING_RGB_COLOR;
        }
    }
}
