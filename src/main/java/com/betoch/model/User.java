package com.betoch.model;

import java.time.LocalDateTime;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Locale;

/** Shared account data. The BCrypt hash is intentionally never returned by a getter. */
public abstract class User {
    private long userId;
    private final String fullName;
    private final String email;
    private final String phone;
    private final PasswordHash passwordHash;
    private boolean active;
    private final LocalDateTime createdAt;

    protected User(long userId, String fullName, String email, String phone,
                   PasswordHash passwordHash, boolean active, LocalDateTime createdAt) {
        if (userId < 0) throw new IllegalArgumentException("User ID cannot be negative.");
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Full name is required.");
        if (email == null || email.isBlank() || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("A valid email is required.");
        }
        if (phone == null || phone.isBlank()) throw new IllegalArgumentException("Phone is required.");
        this.userId = userId;
        this.fullName = fullName.trim();
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.phone = phone.trim();
        this.passwordHash = Objects.requireNonNull(passwordHash, "Password hash is required.");
        this.active = active;
        this.createdAt = Objects.requireNonNullElseGet(createdAt, LocalDateTime::now);
    }

    public abstract UserRole getRole();
    public abstract String getDashboardTitle();

    public final boolean passwordMatches(String plainText) { return passwordHash.matches(plainText); }

    /** Persistence hook: binds the hash without returning it to application or UI code. */
    public final void bindPasswordHash(PreparedStatement statement, int index) throws SQLException {
        passwordHash.bind(statement, index);
    }

    public final void assignUserId(long userId) {
        if (this.userId != 0 || userId <= 0) throw new IllegalStateException("A database ID can only be assigned once.");
        this.userId = userId;
    }

    public long getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public final void setActive(boolean active) { this.active = active; }
}
