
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
                Long landlordId,
                Long neighborhoodId,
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
        public HouseType getHouseType() {
            return HouseType.APARTMENT;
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
                1L,
                1L,
                Property.PropertyStatus.AVAILABLE
        );
    }

    @Test
    public void testConstructor() {

        TestProperty property = createValidProperty();

        assertNull(property.getPropertyId());
        assertEquals("Modern Apartment", property.getTitle());
        assertEquals("A comfortable apartment", property.getDescription());

        assertEquals(
                0,
                new BigDecimal("15000.00")
                        .compareTo(property.getMonthlyRent())
        );

        assertEquals(3, property.getBedrooms());
        assertEquals(1L, property.getLandlordId());
        assertEquals(1L, property.getNeighborhoodId());

        assertEquals(
                Property.PropertyStatus.AVAILABLE,
                property.getStatus()
        );

        assertEquals("", property.getUnitDetail());
    }

    @Test
    public void testValidPropertyId() {
        TestProperty property = createValidProperty();

        property.setPropertyId(10L);

        assertEquals(10L, property.getPropertyId());
        assertEquals(10L, property.getId());
    }

    @Test
    public void testInvalidId() {
        TestProperty property = createValidProperty();

        assertThrows(
                IllegalArgumentException.class,
                () -> property.setPropertyId(0L)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> property.setPropertyId(-1L)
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
                        3, 1L, 1L,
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
                        3, 1L, 1L,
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
                        -1, 1L, 1L,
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
                        3, 1L, 1L,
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
                3, 1L, 1L,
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

    @Test
    public void testValidCoordinates() {
        TestProperty property = createValidProperty();

        property.setLatitude(new BigDecimal("8.9950000"));
        property.setLongitude(new BigDecimal("38.7900000"));

        assertEquals(
                new BigDecimal("8.9950000"),
                property.getLatitude()
        );

        assertEquals(
                new BigDecimal("38.7900000"),
                property.getLongitude()
        );
    }

    @Test
    public void testInvalidLatitude() {
        TestProperty property = createValidProperty();

        assertThrows(
                IllegalArgumentException.class,
                () -> property.setLatitude(new BigDecimal("91"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> property.setLatitude(new BigDecimal("-91"))
        );
    }

    @Test
    public void testInvalidLongitude() {
        TestProperty property = createValidProperty();

        assertThrows(
                IllegalArgumentException.class,
                () -> property.setLongitude(new BigDecimal("181"))
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> property.setLongitude(new BigDecimal("-181"))
        );
    }

    @Test
    public void testUnitDetail() {
        TestProperty property = createValidProperty();

        property.setUnitDetail("Floor 3; balcony; water tank");

        assertEquals(
                "Floor 3; balcony; water tank",
                property.getUnitDetail()
        );
    }
}
