package com.betoch.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class ApartmentTest {

    @Test
    public void testApartmentConstructor() {

        Apartment apartment = new Apartment(
                1,
                "Modern Apartment",
                "Near university",
                new BigDecimal("15000"),
                3,
                Property.PropertyStatus.AVAILABLE,
                4,
                true
        );

        assertEquals(4, apartment.getFloorNumber());
        assertTrue(apartment.hasElevator());
        assertEquals("Apartment", apartment.getHouseTypeLabel());
    }

    @Test
    public void testApartmentWithoutElevator() {

        Apartment apartment = new Apartment(
                2,
                "Small Apartment",
                "City center",
                new BigDecimal("10000"),
                2,
                Property.PropertyStatus.AVAILABLE,
                1,
                false
        );

        assertFalse(apartment.hasElevator());
    }
}