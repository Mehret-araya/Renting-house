package com.betoch.service;

import com.betoch.dao.ConnectionProvider;
import com.betoch.exception.DatabaseException;
import com.betoch.exception.InvalidInputException;
import com.betoch.exception.UnauthorizedActionException;
import com.betoch.model.Landlord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Objects;

/**
 * DRAFT: temporary direct JDBC until Member 2 provides PropertyDAO.
 * The final version should delegate property lookup/update to PropertyDAO
 * while keeping the two writes in one transaction.
 */
public final class PropertyService {
    private final ConnectionProvider connections;

    public PropertyService(ConnectionProvider connections) {
        this.connections = Objects.requireNonNull(connections, "Connection provider is required.");
    }

    public void markRented(long propertyId, long landlordId) {
        validateId(propertyId, "Property ID");
        validateId(landlordId, "Landlord ID");

        try (Connection connection = connections.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                lockAndValidateProperty(connection, propertyId, landlordId);

                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE properties SET status = 'RENTED' "
                                + "WHERE property_id = ? AND landlord_id = ? AND status = 'AVAILABLE'")) {
                    statement.setLong(1, propertyId);
                    statement.setLong(2, landlordId);
                    if (statement.executeUpdate() != 1) {
                        throw new DatabaseException("Property status could not be changed to RENTED.", null);
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE visit_requests SET status = 'REJECTED', reviewed_at = CURRENT_TIMESTAMP "
                                + "WHERE property_id = ? AND status = 'PENDING'")) {
                    statement.setLong(1, propertyId);
                    statement.executeUpdate();
                }

                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not mark the property RENTED.", e);
        }
    }

    public void markRented(Landlord landlord, long propertyId) {
        Objects.requireNonNull(landlord, "Landlord is required.");
        markRented(propertyId, landlord.getUserId());
    }

    private void lockAndValidateProperty(Connection connection, long propertyId, long landlordId)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT landlord_id, status FROM properties WHERE property_id = ? FOR UPDATE")) {
            statement.setLong(1, propertyId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new InvalidInputException("Property not found.");
                }
                if (rows.getLong("landlord_id") != landlordId) {
                    throw new UnauthorizedActionException("Only the owning landlord can mark this property RENTED.");
                }
                if (!"AVAILABLE".equals(rows.getString("status"))) {
                    throw new InvalidInputException("Only an AVAILABLE property can be marked RENTED.");
                }
            }
        }
    }

    private static void validateId(long id, String label) {
        if (id <= 0) {
            throw new InvalidInputException(label + " must be positive.");
        }
    }
}
