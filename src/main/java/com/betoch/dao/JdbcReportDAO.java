package com.betoch.dao;

import com.betoch.exception.DatabaseException;
import com.betoch.model.AreaReport;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcReportDAO implements ReportDAO {
    private final ConnectionProvider connections;

    public JdbcReportDAO(ConnectionProvider connections) {
        this.connections = connections;
    }

    @Override
    public List<AreaReport> findAreaReports() {
        String sql = "SELECT n.name, "
                + "SUM(p.status = 'AVAILABLE') AS available_count, "
                + "ROUND(AVG(p.monthly_rent), 2) AS average_rent, "
                + "(SELECT COUNT(*) FROM visit_requests v "
                + "  JOIN properties vp ON vp.property_id = v.property_id "
                + "  WHERE vp.neighborhood_id = n.neighborhood_id AND v.status = 'PENDING') AS pending_count "
                + "FROM neighborhoods n "
                + "JOIN properties p ON p.neighborhood_id = n.neighborhood_id AND p.status <> 'REMOVED' "
                + "GROUP BY n.neighborhood_id, n.name "
                + "ORDER BY n.name";
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<AreaReport> reports = new ArrayList<>();
            while (rs.next()) {
                reports.add(new AreaReport(
                        rs.getString("name"),
                        rs.getInt("available_count"),
                        rs.getBigDecimal("average_rent"),
                        rs.getInt("pending_count")));
            }
            return reports;
        } catch (SQLException e) {
            throw new DatabaseException("Could not load the report.", e);
        }
    }
}