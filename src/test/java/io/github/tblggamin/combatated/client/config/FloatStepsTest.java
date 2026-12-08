package io.github.tblggamin.combatated.client.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.tblggamin.combatated.feature.FeatureOptions;
import org.junit.jupiter.api.Test;

class FloatStepsTest {
    private static final FloatSteps LINE_WIDTH =
            FloatSteps.of(FeatureOptions.floatRange("lineWidth", 0.5F, 4.0F, 0.25F, 1.0F));

    @Test
    void countsWholeStepsFromTheMinimumToTheMaximum() {
        assertEquals(14, LINE_WIDTH.count());
    }

    @Test
    void stepsAreExactDecimals() {
        FloatSteps opacity = FloatSteps.of(FeatureOptions.floatRange("opacity", 0.1F, 1.0F, 0.05F, 1.0F));

        assertEquals(18, opacity.count());
        assertEquals(0.45F, opacity.value(7));
        assertEquals("0.45", opacity.text(7));
    }

    @Test
    void neverGoesBeyondTheMaximum() {
        FloatSteps steps = FloatSteps.of(FeatureOptions.floatRange("x", 0.0F, 1.0F, 0.3F, 0.0F));

        assertEquals(3, steps.count());
        assertEquals(0.9F, steps.value(3));
    }

    @Test
    void indexIsTheNearestStepWithinTheRange() {
        assertEquals(2, LINE_WIDTH.index(1.0F));
        assertEquals(3, LINE_WIDTH.index(1.2F));
        assertEquals(0, LINE_WIDTH.index(0.1F));
        assertEquals(14, LINE_WIDTH.index(99.0F));
    }

    @Test
    void textHasTheDecimalsOfTheStep() {
        FloatSteps distance = FloatSteps.of(FeatureOptions.floatRange("distance", 1.0F, 256.0F, 1.0F, 32.0F));

        assertEquals("1.00", LINE_WIDTH.text(2));
        assertEquals("4.00", LINE_WIDTH.text(14));
        assertEquals(255, distance.count());
        assertEquals("32", distance.text(31));
    }
}
