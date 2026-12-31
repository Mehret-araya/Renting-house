package com.betoch.dao;

import com.betoch.exception.DatabaseException;
import com.betoch.model.ListingSummary;
import com.betoch.model.UserRole;
import com.betoch.model.UserSummary;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcAdminDAO implements AdminDAO {
    private final ConnectionProvider connections;

    public JdbcAdminDAO(ConnectionProvider connections) {
        this.connections = connections;
    }

    @Override
    public List<UserSummary> findAllUsers() {
        String sql = "SELECT user_id, full_name, email, phone, role, active FROM users ORDER BY user_id";
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<UserSummary> users = new ArrayList<>();
            while (rs.next()) {
                users.add(new UserSummary(
                        rs.getLong("user_id"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        UserRole.valueOf(rs.getString("role")),
                        rs.getBoolean("active")));
            }
            return users;
        } catch (SQLException e) {
            throw new DatabaseException("Could not load users.", e);
        }
    }

    @Override
    public void setUserActive(long userId, boolean active) {
        String sql = "UPDATE users SET active = ? WHERE user_id = ?";
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not change the user.", e);
        }
    }

    @Override
    public List<ListingSummary> findAllListings() {
        String sql = "SELECT p.property_id, p.title, u.full_name, n.name, p.house_type, "
                + "p.monthly_rent, p.status FROM properties p "
                + "JOIN users u ON u.user_id = p.landlord_id "
                + "JOIN neighborhoods n ON n.neighborhood_id = p.neighborhood_id "
                + "ORDER BY p.property_id";
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<ListingSummary> listings = new ArrayList<>();
            while (rs.next()) {
                listings.add(new ListingSummary(
                        rs.getLong("property_id"),
                        rs.getString("title"),
                        rs.getString("full_name"),
                        rs.getString("name"),
                        rs.getString("house_type"),
                        rs.getBigDecimal("monthly_rent"),
                        rs.getString("status")));
            }
            return listings;
        } catch (SQLException e) {
            throw new DatabaseException("Could not load listings.", e);
        }
    }

    @Override
    public void removeListing(long propertyId) {
        String sql = "UPDATE properties SET status = 'REMOVED' WHERE property_id = ?";
        try (Connection con = connections.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, propertyId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Could not remove the listing.", e);
        }
    }
}