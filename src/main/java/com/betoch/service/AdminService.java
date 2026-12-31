package com.betoch.service;

import com.betoch.dao.AdminDAO;
import com.betoch.exception.UnauthorizedActionException;
import com.betoch.model.ListingSummary;
import com.betoch.model.User;
import com.betoch.model.UserRole;
import com.betoch.model.UserSummary;

import java.util.List;
import java.util.Objects;

/** The rules for admin actions. */
public class AdminService {
    private final AdminDAO adminDAO;
    private final User currentUser;

    public AdminService(AdminDAO adminDAO, User currentUser) {
        this.adminDAO = Objects.requireNonNull(adminDAO);
        this.currentUser = currentUser;
    }

    public List<UserSummary> listUsers() {
        requireAdmin();
        return adminDAO.findAllUsers();
    }

    public void deactivateUser(long userId) {
        requireAdmin();
        if (userId == currentUser.getUserId()) {
            throw new UnauthorizedActionException("You cannot deactivate your own account.");
        }
        adminDAO.setUserActive(userId, false);
    }

    public void reactivateUser(long userId) {
        requireAdmin();
        adminDAO.setUserActive(userId, true);
    }

    public List<ListingSummary> listListings() {
        requireAdmin();
        return adminDAO.findAllListings();
    }

    public void removeListing(long propertyId) {
        requireAdmin();
        adminDAO.removeListing(propertyId);
    }

    private void requireAdmin() {
        if (currentUser == null || currentUser.getRole() != UserRole.ADMIN || !currentUser.isActive()) {
            throw new UnauthorizedActionException("Only an administrator can do this.");
        }
    }
}