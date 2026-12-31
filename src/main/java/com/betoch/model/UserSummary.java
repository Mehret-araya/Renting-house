package com.betoch.model;

/** What the admin sees about one user. It has no password, on purpose. */
public record UserSummary(
        long userId,
        String fullName,
        String email,
        String phone,
        UserRole role,
        boolean active) {
}
