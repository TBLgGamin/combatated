package io.github.tblggamin.combatated.client.cooldown_timers;

/** Formats a remaining cooldown as an integer key (cheap to compare) and the text for it. */
final class CooldownText {
    private CooldownText() {}

    /**
     * Whole seconds (negated) from {@code decimalsBelow} seconds up, tenths of a second (positive) below it. Remaining
     * time is always rounded up so the timer never shows zero while the cooldown is still running.
     */
    static int key(float remainingTicks, float decimalsBelow) {
        float seconds = remainingTicks / 20.0F;
        if (seconds >= decimalsBelow) {
            return -(int) Math.ceil(seconds);
        }
        return Math.max(1, (int) Math.ceil(seconds * 10.0F));
    }

    static String text(int key) {
        if (key < 0) {
            return Integer.toString(-key);
        }
        return key / 10 + "." + key % 10;
    }
}
