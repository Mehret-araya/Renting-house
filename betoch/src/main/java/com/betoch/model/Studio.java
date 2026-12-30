package com.betoch.model;

public class Studio extends Property {
    @Override public HouseType getHouseType() { return HouseType.STUDIO; }
    @Override public String getHouseTypeLabel() { return "Studio"; }
    @Override public String getDisplayDetails() {
        String extra = getUnitDetail() == null ? "" : " (furnished: " + getUnitDetail() + ")";
        return super.getDisplayDetails() + extra;
    }
}
