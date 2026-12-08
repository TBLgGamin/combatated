package io.github.tblggamin.combatated.client.stats_hud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class KillCounterTest {
    @Test
    void startsAtZero() {
        assertEquals("K 0  D 0  KD 0.00", KillCounter.format(new KillCounter().key()));
    }

    @Test
    void countsKillsAndDeaths() {
        KillCounter counter = new KillCounter();
        counter.kill();
        counter.kill();
        counter.kill();
        counter.death();

        assertEquals("K 3  D 1  KD 3.00", KillCounter.format(counter.key()));
    }

    @Test
    void resetStartsANewSession() {
        KillCounter counter = new KillCounter();
        counter.kill();
        counter.death();
        counter.reset();

        assertEquals(0, counter.key());
    }

    @Test
    void sameCountsGiveTheSameKey() {
        KillCounter first = new KillCounter();
        KillCounter second = new KillCounter();
        first.kill();
        second.kill();

        assertEquals(first.key(), second.key());
    }

    @Test
    void countsStopAtTheLimit() {
        KillCounter counter = new KillCounter();
        for (int i = 0; i < 10_100; i++) {
            counter.kill();
            counter.death();
        }

        assertEquals("K 9999  D 9999  KD 1.00", KillCounter.format(counter.key()));
    }

    @Test
    void formatsKillsPerDeathWithTwoDecimals() {
        assertEquals("K 5  D 0  KD 5.00", KillCounter.format(5 * 10000));
        assertEquals("K 2  D 3  KD 0.67", KillCounter.format(2 * 10000 + 3));
        assertEquals("K 1  D 8  KD 0.13", KillCounter.format(10000 + 8));
        assertEquals("K 1  D 200  KD 0.01", KillCounter.format(10000 + 200));
    }
}
