package com.betoch.model;

public class Apartment extends Property {
    @Override public HouseType getHouseType() { return HouseType.APARTMENT; }
    @Override public String getHouseTypeLabel() { return "Apartment"; }
    @Override public String getDisplayDetails() {
        String extra = getUnitDetail() == null ? "" : " (floor: " + getUnitDetail() + ")";
        return super.getDisplayDetails() + extra;
    }
}
