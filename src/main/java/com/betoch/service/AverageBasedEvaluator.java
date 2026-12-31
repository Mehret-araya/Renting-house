package com.betoch.service;

import com.betoch.model.PriceCategory;
import java.math.BigDecimal;

public class AverageBasedEvaluator implements PriceEvaluator {
    private static final BigDecimal LOWER = new BigDecimal("0.90");
    private static final BigDecimal UPPER = new BigDecimal("1.10");

    @Override
    public PriceCategory evaluate(BigDecimal rent, BigDecimal areaAverage) {
        // Compare rent with average * limit: no division, so no rounding error at 0.90 and 1.10.
        if (rent.compareTo(areaAverage.multiply(LOWER)) < 0) return PriceCategory.BELOW_MARKET;
        if (rent.compareTo(areaAverage.multiply(UPPER)) <= 0) return PriceCategory.FAIR_PRICE;
        return PriceCategory.ABOVE_AVERAGE;
    }
}
