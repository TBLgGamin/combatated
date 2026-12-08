package io.github.tblggamin.combatated.feature;

import java.util.List;

/** A value for every option of an {@link OptionSet}. */
public final class OptionValues {
    private final List<Option<?>> options;
    private final Object[] values;

    OptionValues(List<Option<?>> options) {
        this.options = options;
        values = new Object[options.size()];
        for (int i = 0; i < values.length; i++) {
            values[i] = options.get(i).defaultValue();
        }
    }

    public <A> A get(Option<A> option) {
        @SuppressWarnings("unchecked") // set() only stores values of the option's own type.
        A value = (A) values[indexOf(option)];
        return value;
    }

    public <A> void set(Option<A> option, A value) {
        values[indexOf(option)] = value;
    }

    private int indexOf(Option<?> option) {
        int index = options.indexOf(option);
        if (index < 0) {
            throw new IllegalArgumentException("Option " + option.name() + " is not in this option set");
        }
        return index;
    }
}
