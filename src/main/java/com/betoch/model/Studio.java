
package com.betoch.model;

import java.math.BigDecimal;

public class Studio extends Property {

    private boolean furnished;

    // No-argument constructor for DAO hydration
    public Studio() {
        super();
    }

    // Parameterized constructor using Long IDs
    public Studio(
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            Long landlordId,
            Long neighborhoodId,
            PropertyStatus status,
            boolean furnished) {

        super(
                title,
                description,
                monthlyRent,
                bedrooms,
                landlordId,
                neighborhoodId,
                status
        );

        this.furnished = furnished;
    }

    public boolean isFurnished() {
        return furnished;
    }

    public void setFurnished(boolean furnished) {
        this.furnished = furnished;
    }

    @Override
    public HouseType getHouseType() {
        return HouseType.STUDIO;
    }

    @Override
    public String getHouseTypeLabel() {
        return "Studio";
    }

    @Override
    public String getDisplayDetails() {
        return "Furnished: " + (furnished ? "Yes" : "No");
    }
}
