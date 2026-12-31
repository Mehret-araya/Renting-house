package com.betoch.model;

import java.math.BigDecimal;

/** One row of the report: the summary of one neighbourhood. */
public record AreaReport(
        String neighborhood,
        int availableCount,
        BigDecimal averageRent,
        int pendingRequests) {
}