package com.betoch.dao;

import com.betoch.model.Admin;
import com.betoch.model.User;

import java.util.Optional;

public interface UserDAO {
    long insert(User user);
    Optional<User> findByEmail(String email);
    long countUsers();
    /** Inserts an admin only if no user exists, guarded by a database advisory lock. */
    long createFirstAdmin(Admin admin);
}
