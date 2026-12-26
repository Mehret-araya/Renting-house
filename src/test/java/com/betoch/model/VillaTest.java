
package com.betoch.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

public class VillaTest {

    @Test
    public void testVillaConstructor() {

        Villa villa = new Villa(
                "Luxury Villa",
                "Spacious family house",
                new BigDecimal("30000"),
                4,
                1, // landlordId
                1, // neighborhoodId
                Property.PropertyStatus.AVAILABLE,
                true,
                true
        );

        assertNull(villa.getId());
        assertEquals("Luxury Villa", villa.getTitle());
        assertEquals(1, villa.getLandlordId());
        assertEquals(1, villa.getNeighborhoodId());

        assertTrue(villa.hasGarden());
        assertTrue(villa.hasParking());
        assertEquals("Villa", villa.getHouseTypeLabel());
    }

    @Test
    public void testVillaWithoutGardenAndParking() {

        Villa villa = new Villa(
                "Simple Villa",
                "Comfortable house",
                new BigDecimal("20000"),
                3,
                2, // landlordId
                1, // neighborhoodId
                Property.PropertyStatus.AVAILABLE,
                false,
                false
        );

        assertFalse(villa.hasGarden());
        assertFalse(villa.hasParking());
    }
}
