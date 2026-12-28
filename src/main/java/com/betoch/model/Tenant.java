package com.betoch.model;

import java.time.LocalDateTime;

public final class Tenant extends User {
    public Tenant(long userId, String fullName, String email, String phone,
                  PasswordHash passwordHash, boolean active, LocalDateTime createdAt) {
        super(userId, fullName, email, phone, passwordHash, active, createdAt);
    }

    @Override public UserRole getRole() { return UserRole.TENANT; }
    @Override public String getDashboardTitle() { return "Tenant Dashboard"; }
}
