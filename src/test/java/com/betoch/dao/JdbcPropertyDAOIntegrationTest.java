
package com.betoch.dao;

import com.betoch.model.*;
import com.betoch.service.AuthService;
import com.betoch.util.DatabaseConnection;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JdbcPropertyDAOIntegrationTest {

    @Test
    void shouldManageAllPropertyTypesAndEnforceOwnership() throws Exception {

        // Never run this integration test against the real database.
        String url = System.getenv("BETOCH_DB_URL");
        Assumptions.assumeTrue(
                url != null && url.contains("betoch_test_db"),
                "Integration test requires betoch_test_db."
        );

        ConnectionProvider connections =
                DatabaseConnection.providerFromEnvironment();

        JdbcUserDAO userDAO = new JdbcUserDAO(connections);
        AuthService authService = new AuthService(userDAO);
        JdbcPropertyDAO propertyDAO = new JdbcPropertyDAO(connections);

        String unique = UUID.randomUUID().toString().replace("-", "");

        // Create real test accounts through the existing authentication service.
        String landlordEmail = "landlord_" + unique + "@test.com";
        String tenantEmail = "tenant_" + unique + "@test.com";

        authService.register(
                "Integration Landlord",
                landlordEmail,
                "+251900000001",
                "test-password-1",
                UserRole.LANDLORD
        );

        authService.register(
                "Integration Tenant",
                tenantEmail,
                "+251900000002",
                "test-password-2",
                UserRole.TENANT
        );

        long landlordId = findUserId(connections, landlordEmail);
        long tenantId = findUserId(connections, tenantEmail);
        long neighborhoodId = findNeighborhoodId(connections);

        // Create all four supported property types.
        Apartment apartment = new Apartment(
                "Test Apartment",
                "Integration test apartment",
                new BigDecimal("12000.00"),
                2,
                landlordId,
                neighborhoodId,
                Property.PropertyStatus.AVAILABLE,
                3,
                true
        );

        Villa villa = new Villa(
                "Test Villa",
                "Integration test villa",
                new BigDecimal("25000.00"),
                4,
                landlordId,
                neighborhoodId,
                Property.PropertyStatus.AVAILABLE,
                new BigDecimal("120.00"),
                true
        );

        Condominium condominium = new Condominium(
                "Test Condominium",
                "Integration test condominium",
                new BigDecimal("18000.00"),
                3,
                landlordId,
                neighborhoodId,
                Property.PropertyStatus.AVAILABLE,
                "Block A"
        );

        Studio studio = new Studio(
                "Test Studio",
                "Integration test studio",
                new BigDecimal("8000.00"),
                1,
                landlordId,
                neighborhoodId,
                Property.PropertyStatus.AVAILABLE,
                true
        );

        List<Property> properties =
                List.of(apartment, villa, condominium, studio);

        // Insert all four properties.
        for (Property property : properties) {
            property.setLatitude(new BigDecimal("9.0300000"));
            property.setLongitude(new BigDecimal("38.7400000"));
            property.setUnitDetail("Integration test unit");

            long id = propertyDAO.insert(property);

            assertTrue(id > 0);
            assertNotNull(property.getPropertyId());
        }

        // Retrieve each property and verify its concrete subtype.
        assertInstanceOf(
                Apartment.class,
                propertyDAO.findById(apartment.getPropertyId()).orElseThrow()
        );

        assertInstanceOf(
                Villa.class,
                propertyDAO.findById(villa.getPropertyId()).orElseThrow()
        );

        assertInstanceOf(
                Condominium.class,
                propertyDAO.findById(condominium.getPropertyId()).orElseThrow()
        );

        assertInstanceOf(
                Studio.class,
                propertyDAO.findById(studio.getPropertyId()).orElseThrow()
        );

        // Update an existing property.
        apartment.setTitle("Updated Test Apartment");
        apartment.setMonthlyRent(new BigDecimal("13500.00"));

        assertTrue(propertyDAO.update(apartment, landlordId));

        Property updated = propertyDAO
                .findById(apartment.getPropertyId())
                .orElseThrow();

        assertEquals("Updated Test Apartment", updated.getTitle());
        assertEquals(
                new BigDecimal("13500.00"),
                updated.getMonthlyRent()
        );

        // Another user must not be allowed to update this property.
        assertFalse(propertyDAO.update(apartment, tenantId));

        // Create a pending visit request for the apartment.
        insertPendingVisitRequest(
                connections,
                apartment.getPropertyId(),
                tenantId
        );

        // Marking the apartment as rented should reject pending requests.
        assertTrue(propertyDAO.updateStatus(
                apartment.getPropertyId(),
                landlordId,
                Property.PropertyStatus.RENTED
        ));

        Property rented = propertyDAO
                .findById(apartment.getPropertyId())
                .orElseThrow();

        assertEquals(Property.PropertyStatus.RENTED, rented.getStatus());

        assertVisitRequestRejected(
                connections,
                apartment.getPropertyId()
        );

        // A different user must not change the property's status.
        assertFalse(propertyDAO.updateStatus(
                villa.getPropertyId(),
                tenantId,
                Property.PropertyStatus.RENTED
        ));

        // Verify that the landlord can retrieve all four properties.
        assertEquals(4, propertyDAO.findByLandlord(landlordId).size());
    }

    private long findUserId(
            ConnectionProvider connections,
            String email
    ) throws Exception {

        String sql = "SELECT user_id FROM users WHERE email = ?";

        try (Connection connection = connections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next(), "Test user was not registered.");
                return result.getLong("user_id");
            }
        }
    }

    private long findNeighborhoodId(
            ConnectionProvider connections
    ) throws Exception {

        String sql = "SELECT neighborhood_id FROM neighborhoods LIMIT 1";

        try (Connection connection = connections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            assertTrue(result.next(), "Test database has no neighborhoods.");
            return result.getLong("neighborhood_id");
        }
    }

    private void insertPendingVisitRequest(
            ConnectionProvider connections,
            long propertyId,
            long tenantId
    ) throws Exception {

        String sql = """
                INSERT INTO visit_requests
                    (property_id, tenant_id, preferred_date, message, status)
                VALUES (?, ?, ?, ?, 'PENDING')
                """;

        try (Connection connection = connections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, propertyId);
            statement.setLong(2, tenantId);
            statement.setDate(
                    3,
                    java.sql.Date.valueOf(LocalDate.now().plusDays(3))
            );
            statement.setString(4, "Integration test visit request");

            assertEquals(1, statement.executeUpdate());
        }
    }

    private void assertVisitRequestRejected(
            ConnectionProvider connections,
            long propertyId
    ) throws Exception {

        String sql = """
                SELECT status, reviewed_at
                FROM visit_requests
                WHERE property_id = ?
                """;

        try (Connection connection = connections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, propertyId);

            try (ResultSet result = statement.executeQuery()) {
                assertTrue(result.next());

                assertEquals("REJECTED", result.getString("status"));
                assertNotNull(result.getTimestamp("reviewed_at"));
            }
        }
    }
}
