package io.github.tblggamin.combatated.client.stats_hud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ClickCounterTest {
    @Test
    void countsClicksWithinTheLastSecond() {
        ClickCounter counter = new ClickCounter();
        for (int i = 0; i < 5; i++) {
            counter.record(i * 200L);
        }

        assertEquals(5, counter.count(900));
    }

    @Test
    void clicksExpireAfterOneSecond() {
        ClickCounter counter = new ClickCounter();
        for (int i = 0; i < 5; i++) {
            counter.record(i * 200L);
        }

        assertEquals(4, counter.count(1000));
    }

    @Test
    void dropsTheOldestClickWhenFull() {
        ClickCounter counter = new ClickCounter();
        for (int i = 0; i < 70; i++) {
            counter.record(500);
        }

        assertEquals(64, counter.count(500));
    }
}
