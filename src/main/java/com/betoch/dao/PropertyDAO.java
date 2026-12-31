package com.betoch.dao;

import com.betoch.model.Property;

import java.util.List;
import java.util.Optional;

public interface PropertyDAO {

    // Create a property together with its type-specific details.
    long insert(Property property);

    // Update an existing property belonging to the specified landlord.
    boolean update(Property property, long landlordId);

    // Find a property using its ID.
    Optional<Property> findById(long propertyId);

    // Find all properties belonging to a particular landlord.
    List<Property> findByLandlord(long landlordId);

    // Change the status of a property owned by the specified landlord.
    boolean updateStatus(
            long propertyId,
            long landlordId,
            Property.PropertyStatus status
    );
}
