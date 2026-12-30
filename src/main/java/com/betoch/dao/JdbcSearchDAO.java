package com.betoch.dao;

import com.betoch.exception.DatabaseException;
import com.betoch.model.*;
import java.sql.*;
import java.util.*;

public class JdbcSearchDAO implements SearchDAO {
    private final ConnectionProvider connections;

    public JdbcSearchDAO(ConnectionProvider connections) {
        this.connections = connections;
    }

    @Override
    public List<Property> findAvailable(SearchCriteria c) {
        // Only fixed text is appended; every user value goes through a ? parameter.
        StringBuilder sql = new StringBuilder("SELECT * FROM properties WHERE status = 'AVAILABLE'");
        List<Object> params = new ArrayList<>();
        if (c.maxBudget() != null)      { sql.append(" AND monthly_rent <= ?");   params.add(c.maxBudget()); }
        if (c.neighborhoodId() != null) { sql.append(" AND neighborhood_id = ?"); params.add(c.neighborhoodId()); }
        if (c.houseType() != null)      { sql.append(" AND house_type = ?");      params.add(c.houseType().name()); }
        sql.append(" ORDER BY monthly_rent");
        return query(sql.toString(), this::map, params.toArray());
    }

    @Override
    public List<GroupStats> findGroupStats() {
        return query("SELECT neighborhood_id, house_type, COUNT(*), AVG(monthly_rent) FROM properties "
                   + "WHERE status <> 'REMOVED' GROUP BY neighborhood_id, house_type",
            rs -> new GroupStats(rs.getLong(1), HouseType.valueOf(rs.getString(2)),
                                 rs.getInt(3), rs.getBigDecimal(4)));
    }

    @Override
    public List<Neighborhood> findNeighborhoods() {
        return query("SELECT neighborhood_id, name FROM neighborhoods ORDER BY name",
            rs -> new Neighborhood(rs.getLong(1), rs.getString(2)));
    }

    @Override
    public List<Landmark> findLandmarks() {
        return query("SELECT name, latitude, longitude FROM landmarks ORDER BY name",
            rs -> new Landmark(rs.getString(1), rs.getDouble(2), rs.getDouble(3)));
    }

    /** Factory: picks the Property subclass from house_type. */
    private Property map(ResultSet rs) throws SQLException {
        Property p = switch (HouseType.valueOf(rs.getString("house_type"))) {
            case APARTMENT -> new Apartment();
            case VILLA -> new Villa();
            case CONDOMINIUM -> new Condominium();
            case STUDIO -> new Studio();
        };
        p.setPropertyId(rs.getLong("property_id"));
        p.setLandlordId(rs.getLong("landlord_id"));
        p.setNeighborhoodId(rs.getLong("neighborhood_id"));
        p.setTitle(rs.getString("title"));
        p.setDescription(rs.getString("description"));
        p.setBedrooms(rs.getInt("bedrooms"));
        p.setMonthlyRent(rs.getBigDecimal("monthly_rent"));
        p.setLatitude(rs.getBigDecimal("latitude"));
        p.setLongitude(rs.getBigDecimal("longitude"));
        p.setUnitDetail(rs.getString("unit_detail"));
        p.setStatus(Property.PropertyStatus.valueOf(rs.getString("status")));
        return p;
    }

    private interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    private <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (rs.next()) rows.add(mapper.map(rs));
                return rows;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not read from the database.", e);
        }
    }
}
