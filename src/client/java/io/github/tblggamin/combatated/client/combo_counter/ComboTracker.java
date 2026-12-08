package io.github.tblggamin.combatated.client.combo_counter;

/** Counts hits in a row; the combo ends when the player is hurt or no hit lands within the timeout. */
final class ComboTracker {
    private final int timeoutTicks;
    private int combo;
    private long lastHitTick;

    ComboTracker(int timeoutTicks) {
        this.timeoutTicks = timeoutTicks;
    }

    /** Records a hit landed at {@code nowTick}. */
    void hit(long nowTick) {
        combo = count(nowTick) + 1;
        lastHitTick = nowTick;
    }

    /** Ends the combo. */
    void hurt() {
        combo = 0;
    }

    /** The combo at {@code nowTick}, 0 once it timed out. */
    int count(long nowTick) {
        // A clock that moved backwards belongs to another world.
        if (nowTick < lastHitTick || nowTick - lastHitTick >= timeoutTicks) {
            combo = 0;
        }
        return combo;
    }
}
