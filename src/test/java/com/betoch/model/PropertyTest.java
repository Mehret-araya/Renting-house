
package com.betoch.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

public class PropertyTest {

    
    private static class TestProperty extends Property {

        public TestProperty(
                int id,
                String title,
                String description,
                BigDecimal monthlyRent,
                int bedrooms,
                PropertyStatus status) {

            super(id, title, description, monthlyRent, bedrooms, status);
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

    // Helper method to create a valid test object
    private TestProperty createValidProperty() {
        return new TestProperty(
                1,
                "Modern Apartment",
                "A comfortable apartment",
                new BigDecimal("15000.00"),
                3,
                Property.PropertyStatus.AVAILABLE
        );
    }

    // Test 1: Constructor initializes fields correctly
    @Test
    public void testConstructor() {

        TestProperty property = createValidProperty();

        assertEquals(1, property.getId());
        assertEquals("Modern Apartment", property.getTitle());
        assertEquals("A comfortable apartment", property.getDescription());
        assertEquals(0, new BigDecimal("15000.00")
                .compareTo(property.getMonthlyRent()));
        assertEquals(3, property.getBedrooms());
        assertEquals(Property.PropertyStatus.AVAILABLE,
                property.getStatus());
    }

    // Test 2: Invalid ID
    @Test
    public void testInvalidId() {
        assertThrows(IllegalArgumentException.class, () ->
                new TestProperty(
                        0, "Apartment", "Description",
                        new BigDecimal("15000"), 3,
                        Property.PropertyStatus.AVAILABLE
                ));
    }

    // Test 3: Invalid title
    @Test
    public void testInvalidTitle() {
        assertThrows(IllegalArgumentException.class, () ->
                new TestProperty(
                        1, " ", "Description",
                        new BigDecimal("15000"), 3,
                        Property.PropertyStatus.AVAILABLE
                ));
    }

    // Test 4: Invalid monthly rent
    @Test
    public void testInvalidMonthlyRent() {
        assertThrows(IllegalArgumentException.class, () ->
                new TestProperty(
                        1, "Apartment", "Description",
                        BigDecimal.ZERO, 3,
                        Property.PropertyStatus.AVAILABLE
                ));
    }

    // Test 5: Negative bedrooms
    @Test
    public void testNegativeBedrooms() {
        assertThrows(IllegalArgumentException.class, () ->
                new TestProperty(
                        1, "Apartment", "Description",
                        new BigDecimal("15000"), -1,
                        Property.PropertyStatus.AVAILABLE
                ));
    }

    // Test 6: Null status
    @Test
    public void testNullStatus() {
        assertThrows(IllegalArgumentException.class, () ->
                new TestProperty(
                        1, "Apartment", "Description",
                        new BigDecimal("15000"), 3, null
                ));
    }

    // Test 7: Title is trimmed
    @Test
    public void testTitleTrimming() {
        TestProperty property = new TestProperty(
                1, "  Modern Apartment  ", "Description",
                new BigDecimal("15000"), 3,
                Property.PropertyStatus.AVAILABLE
        );

        assertEquals("Modern Apartment", property.getTitle());
    }

    // Test 8: Abstract methods
    @Test
    public void testAbstractMethods() {
        TestProperty property = createValidProperty();

        assertEquals("Test Property", property.getHouseTypeLabel());
        assertEquals("Test property details",
                property.getDisplayDetails());
    }
}

