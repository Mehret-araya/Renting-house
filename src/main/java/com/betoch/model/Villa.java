
package com.betoch.model;

import java.math.BigDecimal;

public class Villa extends Property {

    private boolean hasGarden;
    private boolean hasParking;

    public Villa(
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            int landlordId,
            int neighborhoodId,
            PropertyStatus status,
            boolean hasGarden,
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

        this.hasGarden = hasGarden;
        this.hasParking = hasParking;
    }

    public boolean hasGarden() {
        return hasGarden;
    }

    public boolean hasParking() {
        return hasParking;
    }

    @Override
    public String getHouseTypeLabel() {
        return "Villa";
    }

    @Override
    public String getDisplayDetails() {
        return "Garden: " + (hasGarden ? "Yes" : "No") +
                ", Parking: " + (hasParking ? "Yes" : "No");
    }
}
