package com.betoch.dao;

import com.betoch.exception.DatabaseException;
import com.betoch.model.Neighborhood;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class JdbcNeighborhoodDAO implements NeighborhoodDAO {

    private final ConnectionProvider connections;

    public JdbcNeighborhoodDAO(ConnectionProvider connections) {
        this.connections = Objects.requireNonNull(
                connections,
                "Connection provider is required."
        );
    }

    @Override
    public List<Neighborhood> findAll() {
        String sql = """
                SELECT neighborhood_id, name
                FROM neighborhoods
                ORDER BY name
                """;

        List<Neighborhood> neighborhoods = new ArrayList<>();

        try (Connection connection = connections.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                neighborhoods.add(new Neighborhood(
                        result.getLong("neighborhood_id"),
                        result.getString("name")
                ));
            }

            return neighborhoods;

        } catch (SQLException e) {
            throw new DatabaseException(
                    "Could not retrieve neighborhoods.",
                    e
            );
        }
    }
}
