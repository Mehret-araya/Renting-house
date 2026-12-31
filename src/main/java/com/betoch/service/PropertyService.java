package com.betoch.service;

import com.betoch.dao.PropertyDAO;
import com.betoch.exception.InvalidInputException;
import com.betoch.model.Landlord;
import com.betoch.model.Property;

import java.util.Objects;

public final class PropertyService {

    private final PropertyDAO propertyDAO;

    public PropertyService(PropertyDAO propertyDAO) {
        this.propertyDAO = Objects.requireNonNull(
                propertyDAO,
                "Property DAO is required."
        );
    }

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
        Objects.requireNonNull(landlord, "Landlord is required.");
        markRented(propertyId, landlord.getUserId());
    }

    private static void validateId(long id, String label) {
        if (id <= 0) {
            throw new InvalidInputException(
                    label + " must be positive."
            );
        }
    }
}