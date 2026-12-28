package com.betoch.service;

import com.betoch.dao.UserDAO;
import com.betoch.exception.AuthenticationException;
import com.betoch.model.Admin;
import com.betoch.model.Landlord;
import com.betoch.model.PasswordHash;
import com.betoch.model.Tenant;
import com.betoch.model.User;
import com.betoch.model.UserRole;

import java.util.Locale;
import java.util.Objects;

public final class AuthService {
    private final UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = Objects.requireNonNull(userDAO, "UserDAO is required.");
    }

    public User register(String fullName, String email, String phone, String plainPassword, UserRole role) {
        Objects.requireNonNull(role, "Role is required.");
        if (role == UserRole.ADMIN) throw new IllegalArgumentException("ADMIN accounts are created only through first-admin setup.");
        PasswordHash passwordHash = PasswordHash.fromPlainText(plainPassword);
        User user = role == UserRole.LANDLORD
                ? new Landlord(0, fullName, normalizeEmail(email), phone, passwordHash, true, null)
                : new Tenant(0, fullName, normalizeEmail(email), phone, passwordHash, true, null);
        user.assignUserId(userDAO.insert(user));
        return user;
    }

    public User login(String email, String plainPassword) {
        if (email == null || plainPassword == null) throw rejectedLogin();
        User user = userDAO.findByEmail(normalizeEmail(email)).orElseThrow(AuthService::rejectedLogin);
        if (!user.isActive() || !user.passwordMatches(plainPassword)) throw rejectedLogin();
        return user;
    }

    public boolean isFirstAdminSetupRequired() {
        return userDAO.countUsers() == 0;
    }

    public Admin setupFirstAdmin(String fullName, String email, String phone, String plainPassword) {
        if (!isFirstAdminSetupRequired()) {
            throw new IllegalStateException("Initial administrator setup has already been completed.");
        }
        Admin admin = new Admin(0, fullName, normalizeEmail(email), phone,
                PasswordHash.fromPlainText(plainPassword), true, null);
        admin.assignUserId(userDAO.createFirstAdmin(admin));
        return admin;
    }

    private static String normalizeEmail(String email) {
        if (email == null) throw new IllegalArgumentException("Email is required.");
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static AuthenticationException rejectedLogin() {
        return new AuthenticationException("Email or password is incorrect, or this account is inactive.");
    }
}
