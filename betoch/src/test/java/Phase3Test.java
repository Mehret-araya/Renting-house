import com.betoch.dao.SearchDAO;
import com.betoch.exception.InvalidInputException;
import com.betoch.model.*;
import com.betoch.service.*;
import com.betoch.util.DistanceCalculator;
import java.math.BigDecimal;
import java.util.List;

/** Plain Java tests (no library needed). Run main(); it stops at the first failure. */
public class Phase3Test {
    static int passed = 0;

    static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
        passed++;
    }

    static PriceCategory badge(String rent) {
        return new AverageBasedEvaluator().evaluate(new BigDecimal(rent), new BigDecimal("10000"));
    }

    static Property flat(String rent, double lat) {
        Property p = new Apartment();
        p.setNeighborhood("Bole");
        p.setMonthlyRent(new BigDecimal(rent));
        p.setLocation(lat, 38.0);
        return p;
    }

    static SearchService service(int groupSize) {
        SearchDAO fake = new SearchDAO() {
            public List<Property> findAvailable(SearchCriteria c) {
                return List.of(flat("10000", 9.0), flat("10000", 10.0));
            }
            public List<GroupStats> findGroupStats() {
                return List.of(new GroupStats("Bole", HouseType.APARTMENT, groupSize, new BigDecimal("10000")));
            }
            public List<String> findNeighborhoodNames() { return List.of(); }
            public List<Landmark> findLandmarks() { return List.of(); }
        };
        return new SearchService(fake, new PriceAnalysisService(fake, new AverageBasedEvaluator()));
    }

    public static void main(String[] args) {
        check(badge("8999.99") == PriceCategory.BELOW_MARKET, "below 0.90");
        check(badge("9000") == PriceCategory.FAIR_PRICE, "exactly 0.90");
        check(badge("11000") == PriceCategory.FAIR_PRICE, "exactly 1.10");
        check(badge("11000.01") == PriceCategory.ABOVE_AVERAGE, "above 1.10");

        // One degree of latitude is about 111.19 km when R = 6371.
        check(Math.abs(DistanceCalculator.haversineKm(9, 38, 10, 38) - 111.19) < 0.01, "haversine");

        check(service(2).search(SearchCriteria.empty()).get(0).badge() == PriceCategory.NOT_ENOUGH_DATA, "2 listings");
        check(service(3).search(SearchCriteria.empty()).get(0).badge() == PriceCategory.FAIR_PRICE, "3 listings");

        Landmark here = new Landmark("x", 9.0, 38.0);
        check(service(3).search(new SearchCriteria(null, null, null, here, 5.0)).size() == 1, "distance filter");
        try {
            service(3).search(new SearchCriteria(null, null, null, null, 5.0));
            check(false, "distance without landmark");
        } catch (InvalidInputException expected) {
            passed++;
        }
        System.out.println("All " + passed + " checks passed.");
    }
}
