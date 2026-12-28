package com.betoch.model;

import java.math.BigDecimal;

public class Apartment extends Property {

    private int floorNumber;
    private boolean hasElevator;

    // No-argument constructor for DAO hydration
    public Apartment() {
        super();
    }

    // Parameterized constructor using database-compatible IDs
    public Apartment(
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            Long landlordId,
            Long neighborhoodId,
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
    public HouseType getHouseType() {
        return HouseType.APARTMENT;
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