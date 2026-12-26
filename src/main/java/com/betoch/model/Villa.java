package com.betoch.model;

import java.math.BigDecimal;

public class Villa extends Property {

    private boolean hasGarden;
    private boolean hasParking;

    public Villa(
            int id,
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            PropertyStatus status,
            boolean hasGarden,
            boolean hasParking) {

        super(id, title, description, monthlyRent, bedrooms, status);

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
