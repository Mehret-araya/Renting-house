package com.betoch.model;

import java.math.BigDecimal;

/** What the admin sees about one house. */
public record ListingSummary(
        long propertyId,
        String title,
        String landlordName,
        String neighborhood,
        String houseType,
        BigDecimal monthlyRent,
        String status) {
}