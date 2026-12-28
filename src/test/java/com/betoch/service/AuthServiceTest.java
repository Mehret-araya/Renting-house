package com.betoch.service;

import com.betoch.dao.UserDAO;
import com.betoch.exception.AuthenticationException;
import com.betoch.exception.DuplicateEmailException;
import com.betoch.exception.FirstAdminAlreadyExistsException;
import com.betoch.model.Admin;
import com.betoch.model.Landlord;
import com.betoch.model.PasswordHash;
import com.betoch.model.User;
import com.betoch.model.UserRole;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {
    @Test
    void registersLandlordWithHashedPassword() {
        InMemoryUserDAO dao = new InMemoryUserDAO();
        AuthService service = new AuthService(dao);

        User user = service.register("Mekdes Alemu", "MEKDES@example.com", "+251911123456",
                "secure-pass-1", UserRole.LANDLORD);

        assertEquals(UserRole.LANDLORD, user.getRole());
        assertEquals("mekdes@example.com", user.getEmail());
        assertTrue(user.passwordMatches("secure-pass-1"));
        assertFalse(user.passwordMatches("not-the-password"));
        assertEquals("Landlord Dashboard", user.getDashboardTitle());
    }

    @Test
    void rejectsDuplicateEmail() {
        InMemoryUserDAO dao = new InMemoryUserDAO();
        AuthService service = new AuthService(dao);
        service.register("Mekdes Alemu", "mekdes@example.com", "+251911123456", "secure-pass-1", UserRole.LANDLORD);

        assertThrows(DuplicateEmailException.class,
                () -> service.register("Other User", "MEKDES@example.com", "+251911000000", "secure-pass-2", UserRole.TENANT));
    }

    @Test
    void loginReturnsTheCorrectRole() {
        AuthService service = new AuthService(new InMemoryUserDAO());
        service.register("Tenant One", "tenant@example.com", "+251911222222", "tenant-pass-1", UserRole.TENANT);

        User loggedIn = service.login("TENANT@example.com", "tenant-pass-1");

        assertEquals(UserRole.TENANT, loggedIn.getRole());
        assertEquals("Tenant Dashboard", loggedIn.getDashboardTitle());
    }

    @Test
    void rejectsIncorrectPassword() {
        AuthService service = new AuthService(new InMemoryUserDAO());
        service.register("Tenant One", "tenant@example.com", "+251911222222", "tenant-pass-1", UserRole.TENANT);

        assertThrows(AuthenticationException.class, () -> service.login("tenant@example.com", "wrong-pass"));
    }

    @Test
    void rejectsDeactivatedUser() {
        InMemoryUserDAO dao = new InMemoryUserDAO();
        AuthService service = new AuthService(dao);
        User user = service.register("Tenant One", "tenant@example.com", "+251911222222", "tenant-pass-1", UserRole.TENANT);
        user.setActive(false);

        assertThrows(AuthenticationException.class, () -> service.login("tenant@example.com", "tenant-pass-1"));
    }

    @Test
    void passwordHashVerifiesWithoutExposingPlaintext() {
        PasswordHash hash = PasswordHash.fromPlainText("correct-horse-battery");

        assertTrue(hash.matches("correct-horse-battery"));
        assertFalse(hash.matches("incorrect-password"));
        assertFalse(hash.toString().contains("correct-horse-battery"));
    }

    @Test
    void createsFirstAdminOnceAndRejectsPublicAdminRegistration() {
        InMemoryUserDAO dao = new InMemoryUserDAO();
        AuthService service = new AuthService(dao);
        assertTrue(service.isFirstAdminSetupRequired());

        Admin admin = service.setupFirstAdmin("System Admin", "admin@example.com", "+251911000009", "admin-pass-1");

        assertEquals(UserRole.ADMIN, admin.getRole());
        assertFalse(service.isFirstAdminSetupRequired());
        assertThrows(FirstAdminAlreadyExistsException.class,
                () -> dao.createFirstAdmin(new Admin(0, "Other Admin", "other@example.com", "+251911000010",
                        PasswordHash.fromPlainText("admin-pass-2"), true, null)));
        assertThrows(IllegalArgumentException.class,
                () -> service.register("Bad Admin", "bad-admin@example.com", "+251911000011", "admin-pass-3", UserRole.ADMIN));
    }

    private static final class InMemoryUserDAO implements UserDAO {
        private final Map<String, User> users = new HashMap<>();
        private long nextId = 1;

        @Override public long insert(User user) {
            String key = user.getEmail().toLowerCase(Locale.ROOT);
            if (users.containsKey(key)) throw new DuplicateEmailException(key);
            long id = nextId++;
            users.put(key, user);
            return id;
        }

        @Override public Optional<User> findByEmail(String email) {
            return Optional.ofNullable(users.get(email.toLowerCase(Locale.ROOT)));
        }

        @Override public long countUsers() { return users.size(); }

        @Override public long createFirstAdmin(Admin admin) {
            if (!users.isEmpty()) throw new FirstAdminAlreadyExistsException();
            return insert(admin);
        }
    }
}
