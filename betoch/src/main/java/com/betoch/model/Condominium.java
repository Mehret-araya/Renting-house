package com.betoch.model;

public class Condominium extends Property {
    @Override public HouseType getHouseType() { return HouseType.CONDOMINIUM; }
    @Override public String getHouseTypeLabel() { return "Condominium"; }
    @Override public String getDisplayDetails() {
        String extra = getUnitDetail() == null ? "" : " (block: " + getUnitDetail() + ")";
        return super.getDisplayDetails() + extra;
    }
}
