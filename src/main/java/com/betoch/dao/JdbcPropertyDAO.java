
package com.betoch.dao;

import com.betoch.exception.DatabaseException;
import com.betoch.model.Apartment;
import com.betoch.model.Condominium;
import com.betoch.model.HouseType;
import com.betoch.model.Property;
import com.betoch.model.Studio;
import com.betoch.model.Villa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public final class JdbcPropertyDAO implements PropertyDAO {

    private final ConnectionProvider connections;

    public JdbcPropertyDAO(ConnectionProvider connections) {
        this.connections = Objects.requireNonNull(
                connections,
                "Connection provider is required.");
    }

    // CREATE

    @Override
    public long insert(Property property) {
        Objects.requireNonNull(property, "Property is required.");

        String sql = """
                INSERT INTO properties (
                    landlord_id,
                    neighborhood_id,
                    title,
                    house_type,
                    bedrooms,
                    monthly_rent,
                    latitude,
                    longitude,
                    unit_detail,
                    status,
                    description
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = connections.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try {
                long propertyId;

                try (PreparedStatement statement = connection.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS)) {

                    statement.setLong(1, property.getLandlordId());
                    statement.setLong(2, property.getNeighborhoodId());
                    statement.setString(3, property.getTitle());
                    statement.setString(4, property.getHouseType().name());
                    statement.setInt(5, property.getBedrooms());
                    statement.setBigDecimal(6, property.getMonthlyRent());
                    statement.setBigDecimal(7, property.getLatitude());
                    statement.setBigDecimal(8, property.getLongitude());
                    statement.setString(9, property.getUnitDetail());
                    statement.setString(10, property.getStatus().name());
                    statement.setString(11, property.getDescription());

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "Database did not return a property ID.");
                        }

                        propertyId = keys.getLong(1);
                    }
                }

                insertDetails(connection, propertyId, property);

                connection.commit();
                property.setPropertyId(propertyId);

                return propertyId;

            } catch (SQLException | RuntimeException e) {
                rollback(connection);
                throw e;

            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Could not create property.",
                    e);
        }
    }

    // UPDATE

    @Override
    public boolean update(Property property, long landlordId) {
        Objects.requireNonNull(property, "Property is required.");

        if (property.getPropertyId() == null) {
            return false;
        }

        String sql = """
                UPDATE properties
                SET neighborhood_id = ?,
                    title = ?,
                    house_type = ?,
                    bedrooms = ?,
                    monthly_rent = ?,
                    latitude = ?,
                    longitude = ?,
                    unit_detail = ?,
                    description = ?
                WHERE property_id = ?
                  AND landlord_id = ?
                """;

        try (Connection connection = connections.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try {
                if (!lockOwnedProperty(
                        connection,
                        property.getPropertyId(),
                        landlordId)) {
                    connection.commit();
                    return false;
                }

                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setLong(1, property.getNeighborhoodId());
                    statement.setString(2, property.getTitle());
                    statement.setString(3, property.getHouseType().name());
                    statement.setInt(4, property.getBedrooms());
                    statement.setBigDecimal(5, property.getMonthlyRent());
                    statement.setBigDecimal(6, property.getLatitude());
                    statement.setBigDecimal(7, property.getLongitude());
                    statement.setString(8, property.getUnitDetail());
                    statement.setString(9, property.getDescription());
                    statement.setLong(10, property.getPropertyId());
                    statement.setLong(11, landlordId);

                    int affectedRows = statement.executeUpdate();

                    if (affectedRows != 1) {
                        throw new SQLException("Property update failed.");
                    }
                }

                deleteDetails(connection, property.getPropertyId());
                insertDetails(
                        connection,
                        property.getPropertyId(),
                        property);

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                rollback(connection);
                throw e;

            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Could not update property.",
                    e);
        }
    }

    // FIND BY ID

    @Override
    public Optional<Property> findById(long propertyId) {

        String sql = """
                SELECT *
                FROM properties
                WHERE property_id = ?
                """;

        try (Connection connection = connections.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, propertyId);

            try (ResultSet row = statement.executeQuery()) {

                if (!row.next()) {
                    return Optional.empty();
                }

                return Optional.of(mapProperty(connection, row));
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Could not find property.",
                    e);
        }
    }

    // FIND BY LANDLORD

    @Override
    public List<Property> findByLandlord(long landlordId) {

        String sql = """
                SELECT *
                FROM properties
                WHERE landlord_id = ?
                ORDER BY created_at DESC
                """;

        List<Property> properties = new ArrayList<>();

        try (Connection connection = connections.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, landlordId);

            try (ResultSet rows = statement.executeQuery()) {

                while (rows.next()) {
                    properties.add(mapProperty(connection, rows));
                }
            }

            return properties;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Could not retrieve landlord properties.",
                    e);
        }
    }

    // UPDATE STATUS

    @Override
    public boolean updateStatus(
            long propertyId,
            long landlordId,
            Property.PropertyStatus status) {

        Objects.requireNonNull(status, "Property status is required.");

        String updatePropertySql = status == Property.PropertyStatus.RENTED
                ? """
                UPDATE properties
                SET status = ?
                WHERE property_id = ?
                    AND landlord_id = ?
                    AND status = 'AVAILABLE'
                """
                : """
                UPDATE properties
                SET status = ?
                WHERE property_id = ?
                    AND landlord_id = ?
                """;

        String rejectRequestsSql = """
                UPDATE visit_requests
                SET status = 'REJECTED',
                    reviewed_at = CURRENT_TIMESTAMP
                WHERE property_id = ?
                  AND status = 'PENDING'
                """;

        try (Connection connection = connections.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try {
                if (!lockOwnedProperty(
                        connection,
                        propertyId,
                        landlordId)) {
                    connection.commit();
                    return false;
                }

                try (PreparedStatement statement = connection.prepareStatement(updatePropertySql)) {

                    statement.setString(1, status.name());
                    statement.setLong(2, propertyId);
                    statement.setLong(3, landlordId);

                    int affectedRows = statement.executeUpdate();

                    if (affectedRows != 1) {
                        connection.commit();
                        return false;
                    }
                }

                if (status == Property.PropertyStatus.RENTED) {

                    try (PreparedStatement statement = connection.prepareStatement(rejectRequestsSql)) {

                        statement.setLong(1, propertyId);
                        statement.executeUpdate();
                    }
                }

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                rollback(connection);
                throw e;

            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Could not update property status.",
                    e);
        }
    }

    // HELPER: CHECK OWNERSHIP AND LOCK PROPERTY

    private boolean lockOwnedProperty(
            Connection connection,
            long propertyId,
            long landlordId) throws SQLException {

        String sql = """
                SELECT property_id
                FROM properties
                WHERE property_id = ?
                  AND landlord_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, propertyId);
            statement.setLong(2, landlordId);

            try (ResultSet row = statement.executeQuery()) {
                return row.next();
            }
        }
    }

    // HELPER: INSERT TYPE-SPECIFIC DETAILS

    private void insertDetails(
            Connection connection,
            long propertyId,
            Property property) throws SQLException {

        if (property instanceof Apartment apartment) {

            String sql = """
                    INSERT INTO apartment_details
                    (property_id, floor_number, has_elevator)
                    VALUES (?, ?, ?)
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setLong(1, propertyId);
                statement.setInt(2, apartment.getFloorNumber());
                statement.setBoolean(3, apartment.hasElevator());
                statement.executeUpdate();
            }

        } else if (property instanceof Villa villa) {

            String sql = """
                    INSERT INTO villa_details
                    (property_id, garden_size, has_parking)
                    VALUES (?, ?, ?)
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setLong(1, propertyId);
                statement.setBigDecimal(2, villa.getGardenSize());
                statement.setBoolean(3, villa.hasParking());
                statement.executeUpdate();
            }

        } else if (property instanceof Condominium condominium) {

            String sql = """
                    INSERT INTO condominium_details
                    (property_id, block)
                    VALUES (?, ?)
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setLong(1, propertyId);
                statement.setString(2, condominium.getBlock());
                statement.executeUpdate();
            }

        } else if (property instanceof Studio studio) {

            String sql = """
                    INSERT INTO studio_details
                    (property_id, furnished)
                    VALUES (?, ?)
                    """;

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setLong(1, propertyId);
                statement.setBoolean(2, studio.isFurnished());
                statement.executeUpdate();
            }

        } else {
            throw new IllegalArgumentException(
                    "Unsupported property type: " +
                            property.getClass().getName());
        }
    }

    // HELPER: DELETE EXISTING TYPE-SPECIFIC DETAILS

    private void deleteDetails(
            Connection connection,
            long propertyId) throws SQLException {

        String[] tables = {
                "apartment_details",
                "villa_details",
                "condominium_details",
                "studio_details"
        };

        for (String table : tables) {

            String sql = "DELETE FROM " + table +
                    " WHERE property_id = ?";

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setLong(1, propertyId);
                statement.executeUpdate();
            }
        }
    }

    // HELPER: MAP DATABASE ROW TO PROPERTY OBJECT

    private Property mapProperty(
            Connection connection,
            ResultSet row) throws SQLException {

        long propertyId = row.getLong("property_id");
        long landlordId = row.getLong("landlord_id");
        long neighborhoodId = row.getLong("neighborhood_id");

        String title = row.getString("title");
        String description = row.getString("description");

        var monthlyRent = row.getBigDecimal("monthly_rent");
        var latitude = row.getBigDecimal("latitude");
        var longitude = row.getBigDecimal("longitude");

        int bedrooms = row.getInt("bedrooms");

        Property.PropertyStatus status = Property.PropertyStatus.valueOf(
                row.getString("status").toUpperCase(Locale.ROOT));

        HouseType houseType = HouseType.valueOf(
                row.getString("house_type").toUpperCase(Locale.ROOT));

        Property property;

        switch (houseType) {

            case APARTMENT -> {

                String sql = """
                        SELECT floor_number, has_elevator
                        FROM apartment_details
                        WHERE property_id = ?
                        """;

                try (PreparedStatement statement = connection.prepareStatement(sql)) {

                    statement.setLong(1, propertyId);

                    try (ResultSet details = statement.executeQuery()) {

                        if (!details.next()) {
                            throw new SQLException(
                                    "Apartment details missing for property " +
                                            propertyId);
                        }

                        property = new Apartment(
                                title,
                                description,
                                monthlyRent,
                                bedrooms,
                                landlordId,
                                neighborhoodId,
                                status,
                                details.getInt("floor_number"),
                                details.getBoolean("has_elevator"));
                    }
                }
            }

            case VILLA -> {

                String sql = """
                        SELECT garden_size, has_parking
                        FROM villa_details
                        WHERE property_id = ?
                        """;

                try (PreparedStatement statement = connection.prepareStatement(sql)) {

                    statement.setLong(1, propertyId);

                    try (ResultSet details = statement.executeQuery()) {

                        if (!details.next()) {
                            throw new SQLException(
                                    "Villa details missing for property " +
                                            propertyId);
                        }

                        property = new Villa(
                                title,
                                description,
                                monthlyRent,
                                bedrooms,
                                landlordId,
                                neighborhoodId,
                                status,
                                details.getBigDecimal("garden_size"),
                                details.getBoolean("has_parking"));
                    }
                }
            }

            case CONDOMINIUM -> {

                String sql = """
                        SELECT block
                        FROM condominium_details
                        WHERE property_id = ?
                        """;

                try (PreparedStatement statement = connection.prepareStatement(sql)) {

                    statement.setLong(1, propertyId);

                    try (ResultSet details = statement.executeQuery()) {

                        if (!details.next()) {
                            throw new SQLException(
                                    "Condominium details missing for property " +
                                            propertyId);
                        }

                        property = new Condominium(
                                title,
                                description,
                                monthlyRent,
                                bedrooms,
                                landlordId,
                                neighborhoodId,
                                status,
                                details.getString("block"));
                    }
                }
            }

            case STUDIO -> {

                String sql = """
                        SELECT furnished
                        FROM studio_details
                        WHERE property_id = ?
                        """;

                try (PreparedStatement statement = connection.prepareStatement(sql)) {

                    statement.setLong(1, propertyId);

                    try (ResultSet details = statement.executeQuery()) {

                        if (!details.next()) {
                            throw new SQLException(
                                    "Studio details missing for property " +
                                            propertyId);
                        }

                        property = new Studio(
                                title,
                                description,
                                monthlyRent,
                                bedrooms,
                                landlordId,
                                neighborhoodId,
                                status,
                                details.getBoolean("furnished"));
                    }
                }
            }

            default -> throw new SQLException(
                    "Unsupported property type: " + houseType);
        }

        // Populate common fields not included in the constructors.

        property.setPropertyId(propertyId);
        property.setLatitude(latitude);
        property.setLongitude(longitude);
        property.setUnitDetail(row.getString("unit_detail"));

        Timestamp createdAt = row.getTimestamp("created_at");

        if (createdAt != null) {
            property.setCreatedAt(createdAt.toLocalDateTime());
        }

        return property;
    }

    // HELPER: ROLLBACK TRANSACTION

    private void rollback(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // The original exception is more important.
        }
    }
}
