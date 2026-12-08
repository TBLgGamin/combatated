package io.github.tblggamin.combatated.client.stats_hud;

/** Session kills and deaths, and the label that shows them. */
final class KillCounter {
    private static final int MAX_COUNT = 9999;
    private static final int COUNT_RADIX = 10000;

    private int kills;
    private int deaths;

    /** Counts a kill. */
    void kill() {
        kills = Math.min(kills + 1, MAX_COUNT);
    }

    /** Counts a death. */
    void death() {
        deaths = Math.min(deaths + 1, MAX_COUNT);
    }

    /** Starts a new session. */
    void reset() {
        kills = 0;
        deaths = 0;
    }

    /** Both counts in one number, to key a {@link io.github.tblggamin.combatated.client.ui.CachedText}. */
    int key() {
        return kills * COUNT_RADIX + deaths;
    }

    /** The label for a {@link #key()}, such as {@code K 3 D 1 KD 3.00}. */
    static String format(int key) {
        int kills = key / COUNT_RADIX;
        int deaths = key % COUNT_RADIX;
        int divisor = Math.max(deaths, 1);
        // Kills per death in hundredths, rounded half up.
        int hundredths = (kills * 200 + divisor) / (divisor * 2);
        int fraction = hundredths % 100;
        return "K " + kills + "  D " + deaths + "  KD " + hundredths / 100 + "." + (fraction < 10 ? "0" : "")
                + fraction;
    }
}
