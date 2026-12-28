
package com.betoch.model;

import java.math.BigDecimal;

public abstract class Property {

    public enum PropertyStatus {
        AVAILABLE,
        RENTED,
        REMOVED
    }

    private Integer id;
    private String title;
    private String description;
    private BigDecimal monthlyRent;
    private int bedrooms;
    private PropertyStatus status;
    private int landlordId;
    private int neighborhoodId;

    public Property(
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            int landlordId,
            int neighborhoodId,
            PropertyStatus status) {

        setTitle(title);
        setDescription(description);
        setMonthlyRent(monthlyRent);
        setBedrooms(bedrooms);
        setStatus(status);
        setLandlordId(landlordId);
        setNeighborhoodId(neighborhoodId);
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getMonthlyRent() {
        return monthlyRent;
    }

    public int getBedrooms() {
        return bedrooms;
    }

    public PropertyStatus getStatus() {
        return status;
    }

    public int getLandlordId() {
        return landlordId;
    }

    public int getNeighborhoodId() {
        return neighborhoodId;
    }

    public void setId(Integer id) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("ID must be positive.");
        }
        this.id = id;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setMonthlyRent(BigDecimal monthlyRent) {
        if (monthlyRent == null ||
                monthlyRent.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Monthly rent must be greater than zero.");
        }
        this.monthlyRent = monthlyRent;
    }

    public void setBedrooms(int bedrooms) {
        if (bedrooms < 0) {
            throw new IllegalArgumentException(
                    "Bedrooms cannot be negative.");
        }
        this.bedrooms = bedrooms;
    }

    public void setStatus(PropertyStatus status) {
        if (status == null) {
            throw new IllegalArgumentException(
                    "Status cannot be null.");
        }
        this.status = status;
    }

    public void setLandlordId(int landlordId) {
        if (landlordId <= 0) {
            throw new IllegalArgumentException(
                    "Landlord ID must be positive.");
        }
        this.landlordId = landlordId;
    }

    public void setNeighborhoodId(int neighborhoodId) {
        if (neighborhoodId <= 0) {
            throw new IllegalArgumentException(
                    "Neighborhood ID must be positive.");
        }
        this.neighborhoodId = neighborhoodId;
    }

    public abstract HouseType getHouseType();

    public abstract String getHouseTypeLabel();

    public abstract String getDisplayDetails();

    @Override
    public String toString() {
        return "Property{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", monthlyRent=" + monthlyRent +
                ", bedrooms=" + bedrooms +
                ", status=" + status +
                ", houseType='" + getHouseTypeLabel() + '\'' +
                '}';
    }
}
