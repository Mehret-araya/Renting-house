package com.betoch.model;

import java.math.BigDecimal;

/** STAND-IN for Phase 2. Use the team's Property class when merging. */
public abstract class Property {
    private int id;
    private int bedrooms;
    private String title, neighborhood, unitDetail;
    private BigDecimal monthlyRent;
    private double latitude, longitude;

    public abstract HouseType getHouseType();
    public abstract String getHouseTypeLabel();

    public String getDisplayDetails() {
        return getHouseTypeLabel() + " in " + neighborhood + ", " + bedrooms + " bedroom(s)";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBedrooms() { return bedrooms; }
    public void setBedrooms(int bedrooms) { this.bedrooms = bedrooms; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getNeighborhood() { return neighborhood; }
    public void setNeighborhood(String neighborhood) { this.neighborhood = neighborhood; }
    public String getUnitDetail() { return unitDetail; }
    public void setUnitDetail(String unitDetail) { this.unitDetail = unitDetail; }
    public BigDecimal getMonthlyRent() { return monthlyRent; }
    public void setMonthlyRent(BigDecimal rent) {
        if (rent == null || rent.signum() <= 0) throw new IllegalArgumentException("Rent must be above 0");
        this.monthlyRent = rent;
    }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public void setLocation(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }
}
