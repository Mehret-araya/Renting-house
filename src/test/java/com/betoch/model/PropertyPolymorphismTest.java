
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
                1L,
                1L,
                Property.PropertyStatus.AVAILABLE,
                2,
                true
        );

        assertNull(property.getId());
        assertEquals(HouseType.APARTMENT, property.getHouseType());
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
                2L,
                1L,
                Property.PropertyStatus.AVAILABLE,
                new BigDecimal("120.50"),
                false
        );

        assertNull(property.getId());
        assertEquals(HouseType.VILLA, property.getHouseType());
        assertEquals("Villa", property.getHouseTypeLabel());
        assertTrue(property.getDisplayDetails().contains("Garden size: 120.50"));
    }
}
