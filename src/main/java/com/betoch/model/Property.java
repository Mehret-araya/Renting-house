
package com.betoch.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public abstract class Property {

    public enum PropertyStatus {
        AVAILABLE,
        RENTED,
        REMOVED
    }

    private Long propertyId;
    private String title;
    private String description;
    private BigDecimal monthlyRent;
    private int bedrooms;
    private PropertyStatus status;
    private Long landlordId;
    private Long neighborhoodId;

    private BigDecimal latitude;
    private BigDecimal longitude;

    private String unitDetail;
    private LocalDateTime createdAt;

    // No-argument constructor for DAO hydration
    public Property() {
        this.unitDetail = "";
    }

    // Constructor using Long IDs (database BIGINT)
    public Property(
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            Long landlordId,
            Long neighborhoodId,
            PropertyStatus status) {

        this();

        setTitle(title);
        setDescription(description);
        setMonthlyRent(monthlyRent);
        setBedrooms(bedrooms);
        setStatus(status);
        setLandlordId(landlordId);
        setNeighborhoodId(neighborhoodId);
    }

    // Temporary compatibility with older subclasses and tests
    public Property(
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            int landlordId,
            int neighborhoodId,
            PropertyStatus status) {

        this(
                title,
                description,
                monthlyRent,
                bedrooms,
                Long.valueOf(landlordId),
                Long.valueOf(neighborhoodId),
                status
        );
    }

    // Getters

    public Long getPropertyId() {
        return propertyId;
    }

    public Long getId() {
        return propertyId;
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

    public Long getLandlordId() {
        return landlordId;
    }

    public Long getNeighborhoodId() {
        return neighborhoodId;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public String getUnitDetail() {
        return unitDetail;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Setters with validation

    public void setPropertyId(Long propertyId) {
        if (propertyId != null && propertyId <= 0) {
            throw new IllegalArgumentException(
                    "Property ID must be positive.");
        }
        this.propertyId = propertyId;
    }

    public void setId(Long id) {
        setPropertyId(id);
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Title cannot be empty.");
        }

        if (title.trim().length() > 160) {
            throw new IllegalArgumentException(
                    "Title cannot exceed 160 characters.");
        }

        this.title = title.trim();
    }

    public void setDescription(String description) {
        if (description == null) {
            throw new IllegalArgumentException(
                    "Description cannot be null.");
        }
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

    public void setLandlordId(Long landlordId) {
        if (landlordId == null || landlordId <= 0) {
            throw new IllegalArgumentException(
                    "Landlord ID must be positive.");
        }
        this.landlordId = landlordId;
    }

    public void setNeighborhoodId(Long neighborhoodId) {
        if (neighborhoodId == null || neighborhoodId <= 0) {
            throw new IllegalArgumentException(
                    "Neighborhood ID must be positive.");
        }
        this.neighborhoodId = neighborhoodId;
    }

    public void setLatitude(BigDecimal latitude) {
        if (latitude == null ||
                latitude.compareTo(new BigDecimal("-90")) < 0 ||
                latitude.compareTo(new BigDecimal("90")) > 0) {
            throw new IllegalArgumentException(
                    "Latitude must be between -90 and 90.");
        }
        this.latitude = latitude;
    }

    public void setLongitude(BigDecimal longitude) {
        if (longitude == null ||
                longitude.compareTo(new BigDecimal("-180")) < 0 ||
                longitude.compareTo(new BigDecimal("180")) > 0) {
            throw new IllegalArgumentException(
                    "Longitude must be between -180 and 180.");
        }
        this.longitude = longitude;
    }

    public void setUnitDetail(String unitDetail) {
        if (unitDetail == null) {
            throw new IllegalArgumentException(
                    "Unit detail cannot be null.");
        }

        if (unitDetail.length() > 500) {
            throw new IllegalArgumentException(
                    "Unit detail cannot exceed 500 characters.");
        }

        this.unitDetail = unitDetail;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        if (createdAt == null) {
            throw new IllegalArgumentException(
                    "Creation date cannot be null.");
        }
        this.createdAt = createdAt;
    }

    // Abstract methods

    public abstract HouseType getHouseType();

    public abstract String getHouseTypeLabel();

    public abstract String getDisplayDetails();

    @Override
    public String toString() {
        return "Property{" +
                "propertyId=" + propertyId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", monthlyRent=" + monthlyRent +
                ", bedrooms=" + bedrooms +
                ", status=" + status +
                ", houseType='" + getHouseTypeLabel() + '\'' +
                '}';
    }
}
