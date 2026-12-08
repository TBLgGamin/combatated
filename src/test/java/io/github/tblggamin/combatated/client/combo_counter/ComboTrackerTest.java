package io.github.tblggamin.combatated.client.combo_counter;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ComboTrackerTest {
    @Test
    void countsHitsWithinTheTimeout() {
        ComboTracker tracker = new ComboTracker(60);
        tracker.hit(100);
        tracker.hit(130);
        tracker.hit(189);

        assertEquals(3, tracker.count(189));
    }

    @Test
    void endsWhenNoHitLandsWithinTheTimeout() {
        ComboTracker tracker = new ComboTracker(60);
        tracker.hit(100);
        tracker.hit(130);

        assertEquals(2, tracker.count(189));
        assertEquals(0, tracker.count(190));
    }

    @Test
    void startsOverAfterTimingOut() {
        ComboTracker tracker = new ComboTracker(60);
        tracker.hit(100);
        tracker.hit(110);
        tracker.hit(200);

        assertEquals(1, tracker.count(200));
    }

    @Test
    void endsWhenHurt() {
        ComboTracker tracker = new ComboTracker(60);
        tracker.hit(100);
        tracker.hit(110);
        tracker.hurt();

        assertEquals(0, tracker.count(111));
    }

    @Test
    void endsWhenTheClockMovesBackwards() {
        ComboTracker tracker = new ComboTracker(60);
        tracker.hit(1000);

        assertEquals(0, tracker.count(5));
    }
}
