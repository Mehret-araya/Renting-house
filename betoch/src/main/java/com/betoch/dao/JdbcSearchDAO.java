package com.betoch.dao;

import com.betoch.exception.DatabaseException;
import com.betoch.model.*;
import com.betoch.util.DBConnection;
import java.sql.*;
import java.util.*;

public class JdbcSearchDAO implements SearchDAO {

    @Override
    public List<Property> findAvailable(SearchCriteria c) {
        // Only fixed text is appended; every user value goes through a ? parameter.
        StringBuilder sql = new StringBuilder(
            "SELECT p.*, n.name AS neighborhood FROM properties p "
          + "JOIN neighborhoods n ON n.neighborhood_id = p.neighborhood_id "
          + "WHERE p.status = 'AVAILABLE'");
        List<Object> params = new ArrayList<>();
        if (c.maxBudget() != null)    { sql.append(" AND p.monthly_rent <= ?"); params.add(c.maxBudget()); }
        if (c.neighborhood() != null) { sql.append(" AND n.name = ?");          params.add(c.neighborhood()); }
        if (c.houseType() != null)    { sql.append(" AND p.house_type = ?");    params.add(c.houseType().name()); }
        sql.append(" ORDER BY p.monthly_rent");
        return query(sql.toString(), this::map, params.toArray());
    }

    @Override
    public List<GroupStats> findGroupStats() {
        return query("SELECT n.name, p.house_type, COUNT(*), AVG(p.monthly_rent) FROM properties p "
                   + "JOIN neighborhoods n ON n.neighborhood_id = p.neighborhood_id "
                   + "WHERE p.status <> 'REMOVED' GROUP BY n.name, p.house_type",
            rs -> new GroupStats(rs.getString(1), HouseType.valueOf(rs.getString(2)),
                                 rs.getInt(3), rs.getBigDecimal(4)));
    }

    @Override
    public List<String> findNeighborhoodNames() {
        return query("SELECT name FROM neighborhoods ORDER BY name", rs -> rs.getString(1));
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
        p.setId(rs.getInt("property_id"));
        p.setTitle(rs.getString("title"));
        p.setNeighborhood(rs.getString("neighborhood"));
        p.setBedrooms(rs.getInt("bedrooms"));
        p.setMonthlyRent(rs.getBigDecimal("monthly_rent"));
        p.setLocation(rs.getDouble("latitude"), rs.getDouble("longitude"));
        p.setUnitDetail(rs.getString("unit_detail"));
        return p;
    }

    private interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }

    private <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection con = DBConnection.get();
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
