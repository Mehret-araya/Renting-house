
package com.betoch.model;

import java.math.BigDecimal;

public class Villa extends Property {

    private BigDecimal gardenSize;
    private boolean hasParking;

    // No-argument constructor for DAO hydration
    public Villa() {
        super();
    }

    // Parameterized constructor using Long IDs
    public Villa(
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            Long landlordId,
            Long neighborhoodId,
            PropertyStatus status,
            BigDecimal gardenSize,
            boolean hasParking) {

        super(
                title,
                description,
                monthlyRent,
                bedrooms,
                landlordId,
                neighborhoodId,
                status
        );

        setGardenSize(gardenSize);
        this.hasParking = hasParking;
    }

    public BigDecimal getGardenSize() {
        return gardenSize;
    }

    public void setGardenSize(BigDecimal gardenSize) {
        if (gardenSize == null ||
                gardenSize.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Garden size must be greater than zero.");
        }

        this.gardenSize = gardenSize;
    }

    public boolean hasParking() {
        return hasParking;
    }

    public void setHasParking(boolean hasParking) {
        this.hasParking = hasParking;
    }

    @Override
    public HouseType getHouseType() {
        return HouseType.VILLA;
    }

    @Override
    public String getHouseTypeLabel() {
        return "Villa";
    }

    @Override
    public String getDisplayDetails() {
        return "Garden size: " + gardenSize +
                ", Parking: " + (hasParking ? "Yes" : "No");
    }
}
