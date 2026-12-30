package com.betoch.service;

import com.betoch.model.PriceCategory;
import java.math.BigDecimal;

public interface PriceEvaluator {
    PriceCategory evaluate(BigDecimal rent, BigDecimal areaAverage);
}
