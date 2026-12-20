package io.github.aswinsreedhar.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Small helpers so every amount is rounded the same way. */
public final class Money {

    private Money() {
    }

    public static BigDecimal of(Object value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2);
        }
        if (value instanceof BigDecimal bd) {
            return bd.setScale(2, RoundingMode.HALF_UP);
        }
        return new BigDecimal(value.toString()).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal percentOf(BigDecimal amount, int percent) {
        return of(amount.multiply(BigDecimal.valueOf(percent)).divide(BigDecimal.valueOf(100)));
    }
}
