
package com.betoch.model;

import java.math.BigDecimal;

public class Apartment extends Property {

    private int floorNumber;
    private boolean hasElevator;

    public Apartment(
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            int landlordId,
            int neighborhoodId,
            PropertyStatus status,
            int floorNumber,
            boolean hasElevator) {

        super(
                title,
                description,
                monthlyRent,
                bedrooms,
                landlordId,
                neighborhoodId,
                status
        );

        this.floorNumber = floorNumber;
        this.hasElevator = hasElevator;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public boolean hasElevator() {
        return hasElevator;
    }

    @Override
    public String getHouseTypeLabel() {
        return "Apartment";
    }

    @Override
    public String getDisplayDetails() {
        return "Floor: " + floorNumber +
                ", Elevator: " + (hasElevator ? "Yes" : "No");
    }
}
