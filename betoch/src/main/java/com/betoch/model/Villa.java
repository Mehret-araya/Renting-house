package com.betoch.model;

public class Villa extends Property {
    @Override public HouseType getHouseType() { return HouseType.VILLA; }
    @Override public String getHouseTypeLabel() { return "Villa"; }
    @Override public String getDisplayDetails() {
        String extra = getUnitDetail() == null ? "" : " (garden: " + getUnitDetail() + ")";
        return super.getDisplayDetails() + extra;
    }
}
