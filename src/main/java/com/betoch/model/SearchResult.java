package com.betoch.model;

import java.math.BigDecimal;

/** distanceKm and areaAverage are null when not applicable. */
public record SearchResult(Property property, PriceCategory badge,
                           BigDecimal areaAverage, Double distanceKm) { }
