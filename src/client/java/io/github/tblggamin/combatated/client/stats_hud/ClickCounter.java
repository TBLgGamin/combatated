package io.github.tblggamin.combatated.client.stats_hud;

/** Counts the clicks of the last second in a fixed ring buffer, so counting never allocates. */
public final class ClickCounter {
    private static final int CAPACITY = 64;
    private static final long WINDOW_MILLIS = 1000L;

    private final long[] times = new long[CAPACITY];
    private int head;
    private int size;

    public void record(long nowMillis) {
        expire(nowMillis);
        if (size == CAPACITY) {
            head = (head + 1) % CAPACITY;
            size--;
        }
        times[(head + size) % CAPACITY] = nowMillis;
        size++;
    }

    public int count(long nowMillis) {
        expire(nowMillis);
        return size;
    }

    private void expire(long nowMillis) {
        while (size > 0 && nowMillis - times[head] >= WINDOW_MILLIS) {
            head = (head + 1) % CAPACITY;
            size--;
        }
    }
}
