package com.betoch.dao;

import com.betoch.model.*;
import java.util.List;

public interface SearchDAO {
    /** AVAILABLE properties matching budget, neighbourhood and type. */
    List<Property> findAvailable(SearchCriteria criteria);
    /** Count and average rent of all non-removed listings, per neighbourhood and type. */
    List<GroupStats> findGroupStats();
    List<Neighborhood> findNeighborhoods();
    List<Landmark> findLandmarks();
}
