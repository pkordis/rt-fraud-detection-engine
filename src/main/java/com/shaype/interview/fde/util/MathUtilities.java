package com.shaype.interview.fde.util;

import java.math.BigDecimal;

import static java.math.RoundingMode.HALF_UP;

public class MathUtilities {
    public static final BigDecimal ONE_HUNDRED = new BigDecimal(100);

    public static int percentageOf(final BigDecimal value, final BigDecimal total) {
        return value.divide(total, 4, HALF_UP).multiply(ONE_HUNDRED).intValue();
    }
}
