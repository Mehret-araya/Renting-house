package com.betoch.model;

import org.mindrot.jbcrypt.BCrypt;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Objects;

/** Encapsulates a BCrypt credential without exposing the stored hash. */
public final class PasswordHash {
    private final String encoded;

    private PasswordHash(String encoded) {
        if (encoded == null || !encoded.matches("\\$2[aby]\\$\\d\\d\\$.{53}")) {
            throw new IllegalArgumentException("A valid BCrypt password hash is required.");
        }
        this.encoded = encoded;
    }

    public static PasswordHash fromPlainText(String plainText) {
        Objects.requireNonNull(plainText, "Password is required.");
        if (plainText.length() < 8) throw new IllegalArgumentException("Password must contain at least 8 characters.");
        return new PasswordHash(BCrypt.hashpw(plainText, BCrypt.gensalt(12)));
    }

    public static PasswordHash fromDatabase(String encoded) {
        return new PasswordHash(encoded);
    }

    public boolean matches(String plainText) {
        if (plainText == null) return false;
        try {
            return BCrypt.checkpw(plainText, encoded);
        } catch (IllegalArgumentException malformedHash) {
            return false;
        }
    }

    void bind(PreparedStatement statement, int index) throws SQLException {
        statement.setString(index, encoded);
    }
}
