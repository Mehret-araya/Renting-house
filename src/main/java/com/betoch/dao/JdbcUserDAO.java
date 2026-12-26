package com.betoch.dao;

import com.betoch.exception.DatabaseException;
import com.betoch.exception.DuplicateEmailException;
import com.betoch.exception.FirstAdminAlreadyExistsException;
import com.betoch.model.Admin;
import com.betoch.model.Landlord;
import com.betoch.model.PasswordHash;
import com.betoch.model.Tenant;
import com.betoch.model.User;
import com.betoch.model.UserRole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public final class JdbcUserDAO implements UserDAO {
    private static final String FIRST_ADMIN_LOCK = "betoch_first_admin_setup";
    private final ConnectionProvider connections;

    public JdbcUserDAO(ConnectionProvider connections) {
        this.connections = Objects.requireNonNull(connections, "Connection provider is required.");
    }

    @Override
    public long insert(User user) {
        try (Connection connection = connections.getConnection()) {
            return insert(connection, user);
        } catch (SQLException e) {
            if (isDuplicateEmail(e)) throw new DuplicateEmailException(user.getEmail());
            throw new DatabaseException("Could not create account.", e);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT user_id, full_name, email, phone, password_hash, role, active, created_at " +
                "FROM users WHERE email = ?";
        try (Connection connection = connections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, normalizeEmail(email));
            try (ResultSet row = statement.executeQuery()) {
                return row.next() ? Optional.of(map(row)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not look up account.", e);
        }
    }

    @Override
    public long countUsers() {
        try (Connection connection = connections.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM users")) {
            rows.next();
            return rows.getLong(1);
        } catch (SQLException e) {
            throw new DatabaseException("Could not check initial administrator setup.", e);
        }
    }

    @Override
    public long createFirstAdmin(Admin admin) {
        try (Connection connection = connections.getConnection()) {
            boolean originalAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            boolean lockAcquired = false;
            try {
                lockAcquired = acquireFirstAdminLock(connection);
                if (!lockAcquired) throw new DatabaseException("Administrator setup is busy; please try again.", null);
                if (countUsers(connection) != 0) throw new FirstAdminAlreadyExistsException();
                long id = insert(connection, admin);
                connection.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                if (e instanceof SQLException sqlException && isDuplicateEmail(sqlException)) {
                    throw new DuplicateEmailException(admin.getEmail());
                }
                throw e;
            } finally {
                if (lockAcquired) releaseFirstAdminLock(connection);
                connection.setAutoCommit(originalAutoCommit);
            }
        } catch (SQLException e) {
            if (isDuplicateEmail(e)) throw new DuplicateEmailException(admin.getEmail());
            throw new DatabaseException("Could not complete initial administrator setup.", e);
        }
    }

    private long insert(Connection connection, User user) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, phone, password_hash, role, active, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPhone());
            user.bindPasswordHash(statement, 4);
            statement.setString(5, user.getRole().name());
            statement.setBoolean(6, user.isActive());
            statement.setTimestamp(7, Timestamp.valueOf(user.getCreatedAt()));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Database did not return a user ID.");
                return keys.getLong(1);
            }
        }
    }

    private boolean acquireFirstAdminLock(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT GET_LOCK(?, 10)")) {
            statement.setString(1, FIRST_ADMIN_LOCK);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() && rows.getInt(1) == 1;
            }
        }
    }

    private void releaseFirstAdminLock(Connection connection) {
        try (PreparedStatement statement = connection.prepareStatement("SELECT RELEASE_LOCK(?)")) {
            statement.setString(1, FIRST_ADMIN_LOCK);
            statement.executeQuery().close();
        } catch (SQLException ignored) {
            // Closing the connection also releases a MySQL advisory lock.
        }
    }

    private long countUsers(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM users")) {
            rows.next();
            return rows.getLong(1);
        }
    }

    private User map(ResultSet row) throws SQLException {
        long id = row.getLong("user_id");
        String fullName = row.getString("full_name");
        String email = row.getString("email");
        String phone = row.getString("phone");
        PasswordHash hash = PasswordHash.fromDatabase(row.getString("password_hash"));
        UserRole role = UserRole.valueOf(row.getString("role").toUpperCase(Locale.ROOT));
        boolean active = row.getBoolean("active");
        Timestamp created = row.getTimestamp("created_at");
        LocalDateTime createdAt = created == null ? null : created.toLocalDateTime();
        return switch (role) {
            case LANDLORD -> new Landlord(id, fullName, email, phone, hash, active, createdAt);
            case TENANT -> new Tenant(id, fullName, email, phone, hash, active, createdAt);
            case ADMIN -> new Admin(id, fullName, email, phone, hash, active, createdAt);
        };
    }

    private boolean isDuplicateEmail(SQLException e) {
        return "23000".equals(e.getSQLState()) || e.getErrorCode() == 1062;
    }

    private String normalizeEmail(String email) {
        return Objects.requireNonNull(email, "Email is required.").trim().toLowerCase(Locale.ROOT);
    }
}
