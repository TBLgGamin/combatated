package io.github.tblggamin.combatated.client.config;

import io.github.tblggamin.combatated.feature.Option;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * The values a slider can give a {@link Option.FloatRange}: its minimum plus whole steps, never beyond its maximum. The
 * arithmetic is decimal, so steps of 0.1 give 0.1, 0.2 and 0.3 instead of 0.3000001.
 *
 * @param min the first value
 * @param step the distance between two values
 * @param count the number of steps after the first value
 * @param scale the number of decimals needed to write every value
 */
record FloatSteps(BigDecimal min, BigDecimal step, int count, int scale) {
    static FloatSteps of(Option.FloatRange range) {
        BigDecimal min = decimal(range.min());
        BigDecimal step = decimal(range.step());
        int count =
                decimal(range.max()).subtract(min).divideToIntegralValue(step).intValueExact();
        int scale = Math.max(
                0,
                Math.max(
                        min.stripTrailingZeros().scale(),
                        step.stripTrailingZeros().scale()));
        return new FloatSteps(min, step, count, scale);
    }

    /** The step whose value is nearest to {@code value}. */
    int index(float value) {
        long index = decimal(value)
                .subtract(min)
                .divide(step, 0, RoundingMode.HALF_UP)
                .longValue();
        return Math.clamp(index, 0, count);
    }

    float value(int index) {
        return at(index).floatValue();
    }

    /** The value of a step as the slider shows it, with a fixed number of decimals. */
    String text(int index) {
        return at(index).setScale(scale, RoundingMode.UNNECESSARY).toPlainString();
    }

    private BigDecimal at(int index) {
        return min.add(step.multiply(BigDecimal.valueOf(index)));
    }

    private static BigDecimal decimal(float value) {
        return new BigDecimal(Float.toString(value));
    }
}
