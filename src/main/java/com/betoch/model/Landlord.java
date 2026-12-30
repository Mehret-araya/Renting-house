package com.betoch.model;

import java.time.LocalDateTime;

public final class Landlord extends User {
    public Landlord(long userId, String fullName, String email, String phone,
                    PasswordHash passwordHash, boolean active, LocalDateTime createdAt) {
        super(userId, fullName, email, phone, passwordHash, active, createdAt);
    }

    @Override public UserRole getRole() { return UserRole.LANDLORD; }
    @Override public String getDashboardTitle() { return "Landlord Dashboard"; }
}
