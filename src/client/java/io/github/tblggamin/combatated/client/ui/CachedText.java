package io.github.tblggamin.combatated.client.ui;

import java.util.function.IntFunction;

/** A formatted number that is only reformatted when its key changes, so stable values allocate nothing per frame. */
public final class CachedText {
    private int key;
    private String text = "";
    private boolean valid;

    /** The text for {@code key}; pass a non-capturing lambda or method reference as {@code format}. */
    public String get(int key, IntFunction<String> format) {
        if (!valid || key != this.key) {
            this.key = key;
            text = format.apply(key);
            valid = true;
        }
        return text;
    }
}
