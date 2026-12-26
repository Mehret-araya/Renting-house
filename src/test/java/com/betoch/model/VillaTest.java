package com.betoch.model;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class VillaTest {

    @Test
    public void testVillaConstructor() {

        Villa villa = new Villa(
                1,
                "Luxury Villa",
                "Spacious family house",
                new BigDecimal("30000"),
                4,
                Property.PropertyStatus.AVAILABLE,
                true,
                true
        );

        assertTrue(villa.hasGarden());
        assertTrue(villa.hasParking());
        assertEquals("Villa", villa.getHouseTypeLabel());
    }

    @Test
    public void testVillaWithoutGardenAndParking() {

        Villa villa = new Villa(
                2,
                "Simple Villa",
                "Comfortable house",
                new BigDecimal("20000"),
                3,
                Property.PropertyStatus.AVAILABLE,
                false,
                false
        );

        assertFalse(villa.hasGarden());
        assertFalse(villa.hasParking());
    }
}