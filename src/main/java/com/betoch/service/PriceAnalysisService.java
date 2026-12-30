package com.betoch.service;

import com.betoch.dao.SearchDAO;
import com.betoch.model.*;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class PriceAnalysisService {
    private static final int MIN_LISTINGS = 3;

    private final SearchDAO dao;
    private final PriceEvaluator evaluator;
    private final Map<String, BigDecimal> averages = new HashMap<>();
    private final Map<String, Integer> counts = new HashMap<>();

    public PriceAnalysisService(SearchDAO dao, PriceEvaluator evaluator) {
        this.dao = dao;
        this.evaluator = evaluator;
    }

    /** Reloads the cached averages. Call before showing results. */
    public void refresh() {
        averages.clear();
        counts.clear();
        for (GroupStats s : dao.findGroupStats()) {
            String key = key(s.neighborhoodId(), s.houseType());
            averages.put(key, s.average());
            counts.put(key, s.count());
        }
    }

    /** Average for a property's group, or null if the group has fewer than 3 listings. */
    public BigDecimal averageFor(Property p) {
        String key = key(p.getNeighborhoodId(), p.getHouseType());
        return counts.getOrDefault(key, 0) < MIN_LISTINGS ? null : averages.get(key);
    }

    public PriceCategory categorize(Property p) {
        BigDecimal average = averageFor(p);
        return average == null ? PriceCategory.NOT_ENOUGH_DATA
                               : evaluator.evaluate(p.getMonthlyRent(), average);
    }

    private static String key(long neighborhoodId, HouseType type) {
        return neighborhoodId + "|" + type;
    }
}
