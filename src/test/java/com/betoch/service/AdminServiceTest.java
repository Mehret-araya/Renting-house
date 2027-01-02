
package com.betoch.service;

import com.betoch.dao.AdminDAO;
import com.betoch.dao.UserDAO;
import com.betoch.exception.UnauthorizedActionException;
import com.betoch.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AdminServiceTest {

    private static class FakeAdminDAO implements AdminDAO {
        final List<String> calls = new ArrayList<>();

        public List<UserSummary> findAllUsers() {
            return List.of();
        }

        public void setUserActive(long id, boolean active) {
            calls.add("user " + id + " " + active);
        }

        public List<ListingSummary> findAllListings() {
            return List.of();
        }

        public void removeListing(long id) {
            calls.add("remove " + id);
        }
    }

    private static class FakeUserDAO implements UserDAO {
        User latestUser;

        public long insert(User user) {
            return 1;
        }

        public Optional<User> findByEmail(String email) {
            if (latestUser == null || !latestUser.getEmail().equals(email)) {
                return Optional.empty();
            }
            return Optional.of(latestUser);
        }

        public long countUsers() {
            return latestUser == null ? 0 : 1;
        }

        public long createFirstAdmin(Admin admin) {
            latestUser = admin;
            return 1;
        }
    }

    private static final PasswordHash HASH =
            PasswordHash.fromDatabase("$2a$12$" + "a".repeat(53));

    private FakeAdminDAO adminDAO;
    private FakeUserDAO userDAO;
    private Admin loggedInAdmin;

    @BeforeEach
    void setUp() {
        adminDAO = new FakeAdminDAO();
        userDAO = new FakeUserDAO();

        loggedInAdmin = new Admin(
                1, "Admin", "admin@test.com",
                "0900000000", HASH, true, null
        );

        userDAO.latestUser = new Admin(
                1, "Admin", "admin@test.com",
                "0900000000", HASH, true, null
        );
    }

    private AdminService asAdmin() {
        return new AdminService(adminDAO, userDAO, loggedInAdmin);
    }

    @Test
    void adminCanDeactivateAndReactivateUsers() {
        asAdmin().deactivateUser(2);
        asAdmin().reactivateUser(2);

        assertEquals(
                List.of("user 2 false", "user 2 true"),
                adminDAO.calls
        );
    }

    @Test
    void adminCannotDeactivateOwnAccount() {
        assertThrows(
                UnauthorizedActionException.class,
                () -> asAdmin().deactivateUser(1)
        );

        assertTrue(adminDAO.calls.isEmpty());
    }

    @Test
    void adminCanRemoveListing() {
        asAdmin().removeListing(5);
        assertEquals(List.of("remove 5"), adminDAO.calls);
    }

    @Test
    void tenantIsRefused() {
        Tenant tenant = new Tenant(
                3, "Tenant", "tenant@test.com",
                "0900000001", HASH, true, null
        );

        AdminService service = new AdminService(
                adminDAO, userDAO, tenant
        );

        assertThrows(UnauthorizedActionException.class, service::listUsers);
        assertThrows(
                UnauthorizedActionException.class,
                () -> service.removeListing(5)
        );

        assertTrue(adminDAO.calls.isEmpty());
    }

    @Test
    void deactivatedAdminIsRefused() {
        userDAO.latestUser = new Admin(
                1, "Admin", "admin@test.com",
                "0900000000", HASH, false, null
        );

        assertThrows(
                UnauthorizedActionException.class,
                () -> asAdmin().listListings()
        );
    }

    @Test
    void adminDeactivatedAfterLoginIsRefused() {
        // The logged-in object still says active.
        assertTrue(loggedInAdmin.isActive());

        // But the latest database record says inactive.
        userDAO.latestUser.setActive(false);

        assertThrows(
                UnauthorizedActionException.class,
                () -> asAdmin().listUsers()
        );

        assertTrue(adminDAO.calls.isEmpty());
    }

    @Test
    void deletedAdminAccountIsRefused() {
        userDAO.latestUser = null;

        assertThrows(
                UnauthorizedActionException.class,
                () -> asAdmin().listUsers()
        );

        assertTrue(adminDAO.calls.isEmpty());
    }
}