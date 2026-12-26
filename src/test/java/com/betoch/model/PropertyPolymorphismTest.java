
package com.betoch.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class PropertyPolymorphismTest {

    @Test
    public void testApartmentPolymorphism() {

        Property property = new Apartment(
                "Modern Apartment",
                "Near the university",
                new BigDecimal("15000"),
                3,
                1, // landlordId
                1, // neighborhoodId
                Property.PropertyStatus.AVAILABLE,
                2,
                true
        );

        assertNull(property.getId());
        assertEquals("Apartment", property.getHouseTypeLabel());
        assertTrue(property.getDisplayDetails().contains("Floor: 2"));
    }

    @Test
    public void testVillaPolymorphism() {

        Property property = new Villa(
                "Luxury Villa",
                "Beautiful family house",
                new BigDecimal("30000"),
                4,
                2, // landlordId
                1, // neighborhoodId
                Property.PropertyStatus.AVAILABLE,
                true,
                true
        );

        assertNull(property.getId());
        assertEquals("Villa", property.getHouseTypeLabel());
        assertTrue(property.getDisplayDetails().contains("Garden: Yes"));
    }
}
