package io.github.tblggamin.combatated.client.placement_outline;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PlacementOutlineTest {
    @Test
    void fullOpacityStaysBelowAlpha255() {
        assertEquals(0xFE55FF55, PlacementOutline.withOpacity(0xFF55FF55, 1.0F));
    }

    @Test
    void opacityScalesTheAlphaAndKeepsTheRgb() {
        assertEquals(0x80FF5555, PlacementOutline.withOpacity(0xFFFF5555, 0.5F));
    }
}
