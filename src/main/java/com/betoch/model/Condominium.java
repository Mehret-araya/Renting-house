
package com.betoch.model;

import java.math.BigDecimal;

public class Condominium extends Property {

    private String block;

    // No-argument constructor for DAO hydration
    public Condominium() {
        super();
    }

    // Parameterized constructor using Long IDs
    public Condominium(
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            Long landlordId,
            Long neighborhoodId,
            PropertyStatus status,
            String block) {

        super(
                title,
                description,
                monthlyRent,
                bedrooms,
                landlordId,
                neighborhoodId,
                status
        );

        this.block = block;
    }

    public String getBlock() {
        return block;
    }

    public void setBlock(String block) {
        this.block = block;
    }

    @Override
    public HouseType getHouseType() {
        return HouseType.CONDOMINIUM;
    }

    @Override
    public String getHouseTypeLabel() {
        return "Condominium";
    }

    @Override
    public String getDisplayDetails() {
        return "Block: " + block;
    }
}
