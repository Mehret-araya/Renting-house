package com.betoch.dao;

import com.betoch.exception.DatabaseException;
import com.betoch.exception.InvalidInputException;
import com.betoch.exception.UnauthorizedActionException;
import com.betoch.model.VisitRequest;
import com.betoch.model.VisitRequestStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class JdbcVisitRequestDAO implements VisitRequestDAO {
    private final ConnectionProvider connections;

    public JdbcVisitRequestDAO(ConnectionProvider connections) {
        this.connections = Objects.requireNonNull(connections, "Connection provider is required.");
    }

    @Override
    public VisitRequest createRequest(VisitRequest request) {
        try (Connection connection = connections.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                validatePropertyAvailable(connection, request.getPropertyId());
                rejectDuplicatePending(connection, request.getPropertyId(), request.getTenantId());
                long requestId = insert(connection, request);
                connection.commit();
                request.setRequestId(requestId);
                return request;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not create the visit request.", e);
        }
    }

    @Override
    public List<VisitRequest> findByTenant(long tenantId) {
        return query("SELECT request_id, property_id, tenant_id, preferred_date, message, status, created_at, reviewed_at "
                + "FROM visit_requests WHERE tenant_id = ? ORDER BY created_at DESC", tenantId);
    }

    @Override
    public List<VisitRequest> findByLandlord(long landlordId) {
        return query("SELECT v.request_id, v.property_id, v.tenant_id, v.preferred_date, v.message, v.status, "
                + "v.created_at, v.reviewed_at FROM visit_requests v "
                + "JOIN properties p ON p.property_id = v.property_id "
                + "WHERE p.landlord_id = ? ORDER BY v.created_at DESC", landlordId);
    }

    @Override
    public VisitRequest decide(long requestId, long landlordId, VisitRequestStatus decision) {
        if (decision == VisitRequestStatus.PENDING) {
            throw new InvalidInputException("A request decision must be APPROVED or REJECTED.");
        }
        try (Connection connection = connections.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                VisitRequest request = lockRequest(connection, requestId);
                long propertyLandlordId = lockPropertyLandlord(connection, request.getPropertyId());
                if (propertyLandlordId != landlordId) {
                    throw new UnauthorizedActionException("Only the owning landlord can decide this request.");
                }
                if (request.getStatus() != VisitRequestStatus.PENDING) {
                    throw new InvalidInputException("A visit request can be reviewed only once.");
                }
                if (decision == VisitRequestStatus.APPROVED) {
                    rejectDuplicateApproval(connection, request.getPropertyId(), request.getPreferredDate());
                }
                Timestamp reviewedAt = Timestamp.valueOf(LocalDateTime.now());
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE visit_requests SET status = ?, reviewed_at = ? WHERE request_id = ?")) {
                    statement.setString(1, decision.name());
                    statement.setTimestamp(2, reviewedAt);
                    statement.setLong(3, requestId);
                    if (statement.executeUpdate() != 1) throw new DatabaseException("Request decision was not saved.", null);
                }
                connection.commit();
                request.setStatus(decision);
                request.setReviewedAt(reviewedAt.toLocalDateTime());
                return request;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save the visit request decision.", e);
        }
    }

    private void validatePropertyAvailable(Connection connection, long propertyId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT status FROM properties WHERE property_id = ? FOR UPDATE")) {
            statement.setLong(1, propertyId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) throw new InvalidInputException("Property not found.");
                if (!"AVAILABLE".equals(rows.getString("status"))) {
                    throw new InvalidInputException("A visit can be requested only for an AVAILABLE property.");
                }
            }
        }
    }

    private void rejectDuplicatePending(Connection connection, long propertyId, long tenantId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT request_id FROM visit_requests "
                + "WHERE property_id = ? AND tenant_id = ? AND status = 'PENDING' FOR UPDATE")) {
            statement.setLong(1, propertyId);
            statement.setLong(2, tenantId);
            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) throw new InvalidInputException("A pending request already exists for this tenant and property.");
            }
        }
    }

    private long insert(Connection connection, VisitRequest request) throws SQLException {
        String sql = "INSERT INTO visit_requests (property_id, tenant_id, preferred_date, message, status, created_at, reviewed_at) "
                + "VALUES (?, ?, ?, ?, 'PENDING', ?, NULL)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, request.getPropertyId());
            statement.setLong(2, request.getTenantId());
            statement.setDate(3, java.sql.Date.valueOf(request.getPreferredDate()));
            statement.setString(4, request.getMessage());
            statement.setTimestamp(5, Timestamp.valueOf(request.getCreatedAt()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Database did not return a request ID.");
                return keys.getLong(1);
            }
        }
    }

    private VisitRequest lockRequest(Connection connection, long requestId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT request_id, property_id, tenant_id, preferred_date, message, status, created_at, reviewed_at "
                + "FROM visit_requests WHERE request_id = ? FOR UPDATE")) {
            statement.setLong(1, requestId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) throw new InvalidInputException("Visit request not found.");
                return map(rows);
            }
        }
    }

    private long lockPropertyLandlord(Connection connection, long propertyId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT landlord_id FROM properties WHERE property_id = ? FOR UPDATE")) {
            statement.setLong(1, propertyId);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) throw new InvalidInputException("Property not found.");
                return rows.getLong("landlord_id");
            }
        }
    }

    private void rejectDuplicateApproval(Connection connection, long propertyId, java.time.LocalDate date)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT request_id FROM visit_requests "
                + "WHERE property_id = ? AND preferred_date = ? AND status = 'APPROVED' FOR UPDATE")) {
            statement.setLong(1, propertyId);
            statement.setDate(2, java.sql.Date.valueOf(date));
            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next()) throw new InvalidInputException("This property already has an approved visit on that date.");
            }
        }
    }

    private List<VisitRequest> query(String sql, long id) {
        try (Connection connection = connections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                List<VisitRequest> requests = new ArrayList<>();
                while (rows.next()) requests.add(map(rows));
                return requests;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read visit requests.", e);
        }
    }

    private VisitRequest map(ResultSet row) throws SQLException {
        VisitRequest request = new VisitRequest();
        request.setRequestId(row.getLong("request_id"));
        request.setPropertyId(row.getLong("property_id"));
        request.setTenantId(row.getLong("tenant_id"));
        request.setPreferredDate(row.getDate("preferred_date").toLocalDate());
        request.setMessage(row.getString("message"));
        request.setStatus(VisitRequestStatus.valueOf(row.getString("status")));
        Timestamp created = row.getTimestamp("created_at");
        request.setCreatedAt(created == null ? LocalDateTime.now() : created.toLocalDateTime());
        Timestamp reviewed = row.getTimestamp("reviewed_at");
        request.setReviewedAt(reviewed == null ? null : reviewed.toLocalDateTime());
        return request;
    }
}
