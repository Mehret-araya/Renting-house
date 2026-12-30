package com.betoch.model;

import java.math.BigDecimal;

/** A null field means "no filter". */
public record SearchCriteria(BigDecimal maxBudget, Long neighborhoodId, HouseType houseType,
                             Landmark landmark, Double maxDistanceKm) {
    public static SearchCriteria empty() { return new SearchCriteria(null, null, null, null, null); }
}
