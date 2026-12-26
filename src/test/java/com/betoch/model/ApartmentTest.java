
package com.betoch.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class ApartmentTest {

    @Test
    public void testApartmentConstructor() {

        Apartment apartment = new Apartment(
                "Modern Apartment",
                "Near university",
                new BigDecimal("15000"),
                3,
                1, // landlordId
                1, // neighborhoodId
                Property.PropertyStatus.AVAILABLE,
                4,
                true
        );

        assertNull(apartment.getId());
        assertEquals("Modern Apartment", apartment.getTitle());
        assertEquals(1, apartment.getLandlordId());
        assertEquals(1, apartment.getNeighborhoodId());

        assertEquals(4, apartment.getFloorNumber());
        assertTrue(apartment.hasElevator());
        assertEquals("Apartment", apartment.getHouseTypeLabel());
    }

    @Test
    public void testApartmentWithoutElevator() {

        Apartment apartment = new Apartment(
                "Small Apartment",
                "City center",
                new BigDecimal("10000"),
                2,
                2, // landlordId
                1, // neighborhoodId
                Property.PropertyStatus.AVAILABLE,
                1,
                false
        );

        assertFalse(apartment.hasElevator());
    }
}
