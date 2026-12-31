package com.betoch.dao;

import com.betoch.model.ListingSummary;
import com.betoch.model.UserSummary;
import java.util.List;

/** What the admin screens need from the database. */
public interface AdminDAO {
    List<UserSummary> findAllUsers();
    void setUserActive(long userId, boolean active);
    List<ListingSummary> findAllListings();
    void removeListing(long propertyId);
}