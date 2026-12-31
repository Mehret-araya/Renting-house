
package com.betoch.util;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.DriverManager;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @Test
    void shouldConnectToBetochTestDatabase() throws Exception {

        String url = "jdbc:mysql://localhost:3306/betoch_test_db";
        String username = System.getenv("BETOCH_DB_USER");
        String password = System.getenv("BETOCH_DB_PASSWORD");

        assertNotNull(username, "BETOCH_DB_USER must be configured");

        try (Connection connection =
                     DriverManager.getConnection(url, username,
                             password == null ? "" : password)) {

            assertNotNull(connection);
            assertFalse(connection.isClosed());

            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery("SELECT DATABASE()")) {

                assertTrue(result.next());
                assertEquals("betoch_test_db", result.getString(1));
            }
        }
    }
}
