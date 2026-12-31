
package com.betoch.util;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseConnectionTest {

    @Test
    void shouldConnectToBetochDatabase() throws Exception {

        try (Connection connection =
                     DatabaseConnection.providerFromEnvironment()
                             .getConnection()) {

            assertNotNull(connection);
            assertFalse(connection.isClosed());

            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery(
                         "SELECT DATABASE()")) {

                assertTrue(result.next());

                        assertEquals(
                    "betoch_test_db",
                    result.getString(1)
            );
            }
        }
    }
}

