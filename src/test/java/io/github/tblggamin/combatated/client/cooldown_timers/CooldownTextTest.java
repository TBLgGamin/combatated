package io.github.tblggamin.combatated.client.cooldown_timers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CooldownTextTest {
    @Test
    void showsWholeSecondsAtOrAboveTheThreshold() {
        assertEquals("10", CooldownText.text(CooldownText.key(200, 3)));
    }

    @Test
    void showsTenthsBelowTheThresholdRoundedUp() {
        assertEquals("2.1", CooldownText.text(CooldownText.key(41, 3)));
    }

    @Test
    void neverShowsZero() {
        assertEquals("0.1", CooldownText.text(CooldownText.key(1, 3)));
    }

    @Test
    void zeroThresholdMeansWholeSecondsOnly() {
        assertEquals("3", CooldownText.text(CooldownText.key(41, 0)));
    }
}
