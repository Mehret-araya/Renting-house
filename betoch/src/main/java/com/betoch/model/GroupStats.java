package com.betoch.model;

import java.math.BigDecimal;

public record GroupStats(String neighborhood, HouseType houseType, int count, BigDecimal average) { }
