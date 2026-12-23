package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.impl.Authenticator;
import ru.yandex.practicum.impl.SchoolRoleImpl;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class AuthenticatorTest {
    private Authenticator authenticator;
    private User testUser;

    @BeforeEach
    public void beforeEach() {
        Role studentRole = new SchoolRoleImpl(Roles.STUDENT);
        testUser = new User("roo", "🐭", studentRole);
        authenticator = new Authenticator(List.of(testUser), Map.of("roo", "555"));
    }

    @Test
    public void authenticationReturnsUserForValidLoginPassword() {
        User user = authenticator.authenticate("roo", "555");

        assertNotNull(user);
        assertEquals("roo", user.getLogin());
    }

    @Test
    public void authenticationReturnsNullWhenWrongPassword() {
        User user = authenticator.authenticate("roo", "111");

        assertNull(user);
    }

    @Test
    public void authenticationReturnsNullWhenUnknownLogin() {
        User user = authenticator.authenticate("raa", "555");

        assertNull(user);
    }

    @Test
    public void findUserReturnsUserByLogin() {
        User user = authenticator.findUser("roo");
        assertNotNull(user);
        assertEquals("roo", user.getLogin());
    }

    @Test
    public void findUserReturnsNullForUnknownLogin() {
        assertNull(authenticator.findUser("unknown"));
    }


}
