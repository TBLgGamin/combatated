package io.github.tblggamin.combatated.client.armor_hud;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ArmorHudElementTest {
    @Test
    void anyDurabilityLeftRoundsUpToAtLeastOnePercent() {
        assertEquals(1, ArmorHudElement.percent(1, 592));
    }

    @Test
    void fullDurabilityIsOneHundredPercent() {
        assertEquals(100, ArmorHudElement.percent(592, 592));
    }

    @Test
    void noDurabilityLeftIsZeroPercent() {
        assertEquals(0, ArmorHudElement.percent(0, 100));
    }
}
