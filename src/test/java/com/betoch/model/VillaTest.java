
package com.betoch.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class VillaTest {

    @Test
    public void testVillaConstructor() {

        Villa villa = new Villa(
                "Luxury Villa",
                "Villa near the university",
                new BigDecimal("25000"),
                4,
                1L,
                2L,
                Property.PropertyStatus.AVAILABLE,
                new BigDecimal("120.50"),
                true
        );

        assertEquals(new BigDecimal("120.50"), villa.getGardenSize());
        assertTrue(villa.hasParking());
        assertEquals(HouseType.VILLA, villa.getHouseType());
        assertEquals("Villa", villa.getHouseTypeLabel());
    }

    @Test
    public void testVillaWithoutGardenAndParking() {

        Villa villa = new Villa(
                "Simple Villa",
                "A simple residential villa",
                new BigDecimal("18000"),
                3,
                1L,
                2L,
                Property.PropertyStatus.AVAILABLE,
                new BigDecimal("1.00"),
                false
        );

        assertEquals(new BigDecimal("1.00"), villa.getGardenSize());
        assertFalse(villa.hasParking());
    }

    @Test
    public void testInvalidGardenSize() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new Villa(
                        "Invalid Villa",
                        "Invalid garden size",
                        new BigDecimal("20000"),
                        3,
                        1L,
                        2L,
                        Property.PropertyStatus.AVAILABLE,
                        BigDecimal.ZERO,
                        false
                )
        );
    }
}
