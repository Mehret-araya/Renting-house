package com.betoch.dao;

import com.betoch.model.UserSummary;
import java.util.List;

/** What the admin screen needs from the database. */
public interface AdminDAO {
    List<UserSummary> findAllUsers();
    void setUserActive(long userId, boolean active);
}