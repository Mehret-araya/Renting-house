package com.betoch.service;

import com.betoch.dao.SearchDAO;
import com.betoch.exception.InvalidInputException;
import com.betoch.model.*;
import com.betoch.util.DistanceCalculator;
import java.util.ArrayList;
import java.util.List;

public class SearchService {
    private final SearchDAO dao;
    private final PriceAnalysisService prices;

    public SearchService(SearchDAO dao, PriceAnalysisService prices) {
        this.dao = dao;
        this.prices = prices;
    }

    public List<SearchResult> search(SearchCriteria c) {
        validate(c);
        prices.refresh();
        List<SearchResult> results = new ArrayList<>();
        for (Property p : dao.findAvailable(c)) {
            Double km = c.landmark() == null ? null : DistanceCalculator.haversineKm(
                    c.landmark().latitude(), c.landmark().longitude(),
                    p.getLatitude().doubleValue(), p.getLongitude().doubleValue());
            if (c.maxDistanceKm() != null && km > c.maxDistanceKm()) continue;
            results.add(new SearchResult(p, prices.categorize(p), prices.averageFor(p), km));
        }
        return results;
    }

    public List<Neighborhood> neighborhoods() { return dao.findNeighborhoods(); }
    public List<Landmark> landmarks() { return dao.findLandmarks(); }

    private void validate(SearchCriteria c) {
        if (c.maxBudget() != null && c.maxBudget().signum() <= 0)
            throw new InvalidInputException("Budget must be greater than 0.");
        if (c.maxDistanceKm() != null) {
            if (!(c.maxDistanceKm() > 0) || c.maxDistanceKm().isInfinite())
                throw new InvalidInputException("Distance must be greater than 0 km.");
            if (c.landmark() == null)
                throw new InvalidInputException("Choose a landmark to measure the distance from.");
        }
    }
}
