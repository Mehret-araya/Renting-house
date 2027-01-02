package com.betoch.dao;

import com.betoch.model.Neighborhood;
import java.util.List;

public interface NeighborhoodDAO {
    List<Neighborhood> findAll();
}
