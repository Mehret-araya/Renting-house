
package com.betoch.model;

import java.math.BigDecimal;

public abstract class Property {

    
    public enum PropertyStatus {
        AVAILABLE,
        RENTED,
        REMOVED
    }

    
    private int id;
    private String title;
    private String description;
    private BigDecimal monthlyRent;
    private int bedrooms;
    private PropertyStatus status;

    
    public Property(
            int id,
            String title,
            String description,
            BigDecimal monthlyRent,
            int bedrooms,
            PropertyStatus status) {

        setId(id);
        setTitle(title);
        setDescription(description);
        setMonthlyRent(monthlyRent);
        setBedrooms(bedrooms);
        setStatus(status);
    }

    
    public int getId() {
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

   
    
    public void setId(int id) {
        if (id <= 0) {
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
        if (monthlyRent == null || monthlyRent.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Monthly rent must be greater than zero.");
        }
        this.monthlyRent = monthlyRent;
    }

    public void setBedrooms(int bedrooms) {
        if (bedrooms < 0) {
            throw new IllegalArgumentException("Bedrooms cannot be negative.");
        }
        this.bedrooms = bedrooms;
    }

    public void setStatus(PropertyStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null.");
        }
        this.status = status;
    }

    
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
