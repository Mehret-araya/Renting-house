package com.betoch.util;

import com.betoch.dao.ConnectionProvider;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Reads database credentials from the environment; no credentials are stored in source. */
public final class DatabaseConnection {
    private DatabaseConnection() { }

    public static ConnectionProvider providerFromEnvironment() {
        String url = System.getenv().getOrDefault("BETOCH_DB_URL", "jdbc:mysql://localhost:3306/betoch_db");
        String username = System.getenv("BETOCH_DB_USER");
        String password = System.getenv("BETOCH_DB_PASSWORD");
        if (username == null || username.isBlank()) {
            throw new IllegalStateException("Set BETOCH_DB_USER before connecting to MySQL.");
        }
        String configuredPassword = password == null ? "" : password;
        return () -> DriverManager.getConnection(url, username, configuredPassword);
    }
}
