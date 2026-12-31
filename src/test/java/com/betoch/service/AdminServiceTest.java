package com.betoch.service;

import com.betoch.dao.AdminDAO;
import com.betoch.exception.UnauthorizedActionException;
import com.betoch.model.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdminServiceTest {

    /** A pretend database that only remembers what it was asked to do. */
    private static class FakeAdminDAO implements AdminDAO {
        final List<String> calls = new ArrayList<>();
        public List<UserSummary> findAllUsers() { return List.of(); }
        public void setUserActive(long id, boolean active) { calls.add("user " + id + " " + active); }
        public List<ListingSummary> findAllListings() { return List.of(); }
        public void removeListing(long id) { calls.add("remove " + id); }
    }

    // Looks like a BCrypt hash. These tests never check a password.
    private static final PasswordHash HASH = PasswordHash.fromDatabase("$2a$12$" + "a".repeat(53));
    private final FakeAdminDAO dao = new FakeAdminDAO();

    private AdminService asAdmin() {
        return new AdminService(dao, new Admin(1, "Admin", "admin@test.com", "0900000000", HASH, true, null));
    }

    @Test
    void adminCanDeactivateAndReactivateUsers() {
        asAdmin().deactivateUser(2);
        asAdmin().reactivateUser(2);
        assertEquals(List.of("user 2 false", "user 2 true"), dao.calls);
    }

    @Test
    void adminCannotDeactivateOwnAccount() {
        assertThrows(UnauthorizedActionException.class, () -> asAdmin().deactivateUser(1));
        assertTrue(dao.calls.isEmpty());
    }

    @Test
    void adminCanRemoveListing() {
        asAdmin().removeListing(5);
        assertEquals(List.of("remove 5"), dao.calls);
    }

    @Test
    void tenantIsRefused() {
        AdminService service = new AdminService(dao,
                new Tenant(3, "Tenant", "tenant@test.com", "0900000001", HASH, true, null));
        assertThrows(UnauthorizedActionException.class, service::listUsers);
        assertThrows(UnauthorizedActionException.class, () -> service.removeListing(5));
        assertTrue(dao.calls.isEmpty());
    }

    @Test
    void deactivatedAdminIsRefused() {
        AdminService service = new AdminService(dao,
                new Admin(4, "Old", "old@test.com", "0900000002", HASH, false, null));
        assertThrows(UnauthorizedActionException.class, service::listListings);
    }
}