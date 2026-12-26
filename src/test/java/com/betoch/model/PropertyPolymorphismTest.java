package com.betoch.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class PropertyPolymorphismTest {

    @Test
    public void testApartmentPolymorphism() {

        Property property = new Apartment(
                1,
                "Modern Apartment",
                "Near the university",
                new BigDecimal("15000"),
                3,
                Property.PropertyStatus.AVAILABLE,
                2,
                true
        );

        assertEquals("Apartment", property.getHouseTypeLabel());
        assertTrue(property.getDisplayDetails().contains("Floor: 2"));
    }

    @Test
    public void testVillaPolymorphism() {

        Property property = new Villa(
                2,
                "Luxury Villa",
                "Beautiful family house",
                new BigDecimal("30000"),
                4,
                Property.PropertyStatus.AVAILABLE,
                true,
                true
        );

        assertEquals("Villa", property.getHouseTypeLabel());
        assertTrue(property.getDisplayDetails().contains("Garden: Yes"));
    }
}
