package com.betoch.model;

import java.math.BigDecimal;

public record GroupStats(long neighborhoodId, HouseType houseType, int count, BigDecimal average) { }
