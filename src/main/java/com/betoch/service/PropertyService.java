package com.betoch.service;

import com.betoch.dao.PropertyDAO;
import com.betoch.exception.InvalidInputException;
import com.betoch.model.Landlord;
import com.betoch.model.Property;

import java.util.List;
import java.util.Objects;

public final class PropertyService {

    private final PropertyDAO propertyDAO;

    public PropertyService(PropertyDAO propertyDAO) {
        this.propertyDAO = Objects.requireNonNull(
                propertyDAO,
                "Property DAO is required."
        );
    }

    // ---------------- MARK RENTED ----------------

    public void markRented(long propertyId, long landlordId) {
        validateId(propertyId, "Property ID");
        validateId(landlordId, "Landlord ID");

        boolean updated = propertyDAO.updateStatus(
                propertyId,
                landlordId,
                Property.PropertyStatus.RENTED
        );

        if (!updated) {
            throw new InvalidInputException(
                    "Property could not be marked RENTED. "
                    + "Check that it exists, belongs to you, "
                    + "and is currently AVAILABLE."
            );
        }
    }

    public void markRented(Landlord landlord, long propertyId) {
        validateLandlord(landlord);
        markRented(propertyId, landlord.getUserId());
    }

    // ---------------- MARK REMOVED ----------------

    public void markRemoved(long propertyId, long landlordId) {
        validateId(propertyId, "Property ID");
        validateId(landlordId, "Landlord ID");

        boolean updated = propertyDAO.updateStatus(
                propertyId,
                landlordId,
                Property.PropertyStatus.REMOVED
        );

        if (!updated) {
            throw new InvalidInputException(
                    "Property could not be removed. "
                    + "Check that it exists and belongs to you."
            );
        }
    }

    public void markRemoved(Landlord landlord, long propertyId) {
        validateLandlord(landlord);
        markRemoved(propertyId, landlord.getUserId());
    }

    // ---------------- CREATE PROPERTY ----------------

    public long createProperty(Property property) {
        Objects.requireNonNull(property, "Property is required.");

        validateId(property.getLandlordId(), "Landlord ID");

        return propertyDAO.insert(property);
    }

    public long createProperty(Landlord landlord, Property property) {
        validateLandlord(landlord);
        Objects.requireNonNull(property, "Property is required.");

        if (!Objects.equals(
                property.getLandlordId(),
                landlord.getUserId()
        )) {
            throw new InvalidInputException(
                    "You can only create properties under your own account."
            );
        }

        return propertyDAO.insert(property);
    }

    // ---------------- UPDATE PROPERTY ----------------

    public void updateProperty(Property property, long landlordId) {
        Objects.requireNonNull(property, "Property is required.");

        validateId(property.getPropertyId(), "Property ID");
        validateId(landlordId, "Landlord ID");

        if (!Objects.equals(property.getLandlordId(), landlordId)) {
            throw new InvalidInputException(
                    "You can only update your own properties."
            );
        }

        boolean updated = propertyDAO.update(property, landlordId);

        if (!updated) {
            throw new InvalidInputException(
                    "Property could not be updated. "
                    + "Make sure it belongs to you."
            );
        }
    }

    public void updateProperty(Landlord landlord, Property property) {
        validateLandlord(landlord);
        Objects.requireNonNull(property, "Property is required.");

        if (!Objects.equals(
                property.getLandlordId(),
                landlord.getUserId()
        )) {
            throw new InvalidInputException(
                    "You can only update your own properties."
            );
        }

        updateProperty(property, landlord.getUserId());
    }

    // ---------------- LIST MY PROPERTIES ----------------

    public List<Property> getMyProperties(long landlordId) {
        validateId(landlordId, "Landlord ID");
        return propertyDAO.findByLandlord(landlordId);
    }

    public List<Property> getMyProperties(Landlord landlord) {
        validateLandlord(landlord);
        return getMyProperties(landlord.getUserId());
    }

    // ---------------- VALIDATION ----------------

    private static void validateLandlord(Landlord landlord) {
        Objects.requireNonNull(landlord, "Landlord is required.");
        validateId(landlord.getUserId(), "Landlord ID");
    }

    private static void validateId(long id, String label) {
        if (id <= 0) {
            throw new InvalidInputException(
                    label + " must be positive."
            );
        }
    }
}