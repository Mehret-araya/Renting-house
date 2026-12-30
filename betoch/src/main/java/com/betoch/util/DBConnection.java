package com.betoch.util;

import java.sql.*;

/** STAND-IN for Phase 1. Reads settings from environment variables, so no password is in the code. */
public final class DBConnection {
    private DBConnection() { }

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(
            env("BETOCH_DB_URL", "jdbc:mysql://localhost:3306/betoch_phase3_demo"),
            env("BETOCH_DB_USER", "root"),
            env("BETOCH_DB_PASSWORD", ""));
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null ? fallback : value;
    }
}
