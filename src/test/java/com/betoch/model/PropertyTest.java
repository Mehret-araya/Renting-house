
package com.betoch.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

public class PropertyTest {

    private static class TestProperty extends Property {

        public TestProperty(
                String title,
                String description,
                BigDecimal monthlyRent,
                int bedrooms,
                int landlordId,
                int neighborhoodId,
                PropertyStatus status) {

            super(
                    title,
                    description,
                    monthlyRent,
                    bedrooms,
                    landlordId,
                    neighborhoodId,
                    status
            );
        }

        @Override
        public String getHouseTypeLabel() {
            return "Test Property";
        }

        @Override
        public String getDisplayDetails() {
            return "Test property details";
        }
    }

    private TestProperty createValidProperty() {
        return new TestProperty(
                "Modern Apartment",
                "A comfortable apartment",
                new BigDecimal("15000.00"),
                3,
                1,
                1,
                Property.PropertyStatus.AVAILABLE
        );
    }

    @Test
    public void testConstructor() {

        TestProperty property = createValidProperty();

        assertNull(property.getId());
        assertEquals("Modern Apartment", property.getTitle());
        assertEquals("A comfortable apartment", property.getDescription());

        assertEquals(
                0,
                new BigDecimal("15000.00")
                        .compareTo(property.getMonthlyRent())
        );

        assertEquals(3, property.getBedrooms());
        assertEquals(1, property.getLandlordId());
        assertEquals(1, property.getNeighborhoodId());

        assertEquals(
                Property.PropertyStatus.AVAILABLE,
                property.getStatus()
        );
    }

    @Test
    public void testInvalidId() {
        TestProperty property = createValidProperty();

        assertThrows(
                IllegalArgumentException.class,
                () -> property.setId(0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> property.setId(-1)
        );
    }

    @Test
    public void testInvalidTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TestProperty(
                        " ",
                        "Description",
                        new BigDecimal("15000"),
                        3, 1, 1,
                        Property.PropertyStatus.AVAILABLE
                )
        );
    }

    @Test
    public void testInvalidMonthlyRent() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TestProperty(
                        "Apartment",
                        "Description",
                        BigDecimal.ZERO,
                        3, 1, 1,
                        Property.PropertyStatus.AVAILABLE
                )
        );
    }

    @Test
    public void testNegativeBedrooms() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TestProperty(
                        "Apartment",
                        "Description",
                        new BigDecimal("15000"),
                        -1, 1, 1,
                        Property.PropertyStatus.AVAILABLE
                )
        );
    }

    @Test
    public void testNullStatus() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TestProperty(
                        "Apartment",
                        "Description",
                        new BigDecimal("15000"),
                        3, 1, 1,
                        null
                )
        );
    }

    @Test
    public void testTitleTrimming() {
        TestProperty property = new TestProperty(
                "  Modern Apartment  ",
                "Description",
                new BigDecimal("15000"),
                3, 1, 1,
                Property.PropertyStatus.AVAILABLE
        );

        assertEquals("Modern Apartment", property.getTitle());
    }

    @Test
    public void testAbstractMethods() {
        TestProperty property = createValidProperty();

        assertEquals("Test Property", property.getHouseTypeLabel());

        assertEquals(
                "Test property details",
                property.getDisplayDetails()
        );
    }
}
