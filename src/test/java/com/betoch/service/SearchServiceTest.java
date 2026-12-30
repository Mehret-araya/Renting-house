package com.betoch.service;

import com.betoch.dao.SearchDAO;
import com.betoch.exception.InvalidInputException;
import com.betoch.model.*;
import com.betoch.util.DistanceCalculator;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SearchServiceTest {

    private static PriceCategory badge(String rent) {
        return new AverageBasedEvaluator().evaluate(new BigDecimal(rent), new BigDecimal("10000"));
    }

    private static Property flat(String latitude) {
        Property p = new Apartment();
        p.setNeighborhoodId(1L);
        p.setMonthlyRent(new BigDecimal("10000"));
        p.setLatitude(new BigDecimal(latitude));
        p.setLongitude(new BigDecimal("38"));
        return p;
    }

    private static SearchService service(int groupSize) {
        SearchDAO fake = new SearchDAO() {
            public List<Property> findAvailable(SearchCriteria c) { return List.of(flat("9"), flat("10")); }
            public List<GroupStats> findGroupStats() {
                return List.of(new GroupStats(1, HouseType.APARTMENT, groupSize, new BigDecimal("10000")));
            }
            public List<Neighborhood> findNeighborhoods() { return List.of(); }
            public List<Landmark> findLandmarks() { return List.of(); }
        };
        return new SearchService(fake, new PriceAnalysisService(fake, new AverageBasedEvaluator()));
    }

    @Test void badgeBoundaries() {
        assertEquals(PriceCategory.BELOW_MARKET, badge("8999.99"));
        assertEquals(PriceCategory.FAIR_PRICE, badge("9000"));
        assertEquals(PriceCategory.FAIR_PRICE, badge("11000"));
        assertEquals(PriceCategory.ABOVE_AVERAGE, badge("11000.01"));
    }

    @Test void needsThreeListings() {
        assertEquals(PriceCategory.NOT_ENOUGH_DATA, service(2).search(SearchCriteria.empty()).get(0).badge());
        assertEquals(PriceCategory.FAIR_PRICE, service(3).search(SearchCriteria.empty()).get(0).badge());
    }

    @Test void distance() {
        assertEquals(111.19, DistanceCalculator.haversineKm(9, 38, 10, 38), 0.01);
        Landmark here = new Landmark("x", 9, 38);
        assertEquals(1, service(3).search(new SearchCriteria(null, null, null, here, 5.0)).size());
        assertThrows(InvalidInputException.class,
                () -> service(3).search(new SearchCriteria(null, null, null, null, 5.0)));
    }
}
