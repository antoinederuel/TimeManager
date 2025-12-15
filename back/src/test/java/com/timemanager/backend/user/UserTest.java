package com.timemanager.backend.user;

import com.timemanager.backend.role.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ✅ Tests unitaires pour l'entité User.
 * Vérifie Lombok, UserDetails et cohérence des données.
 */
class UserTest {

    private User user;
    private Role role;

    @BeforeEach
    void setUp() {
        role = new Role("MANAGER");
        user = new User("123", "John", "Doe", "pass123",
                "john.doe@mail.com", "0600000000", role);
    }

    @Test
    void shouldReturnRoleAuthority() {
        var authorities = user.getAuthorities();
        assertEquals(1, authorities.size());
        assertTrue(authorities.contains(new SimpleGrantedAuthority("MANAGER")));
    }

    @Test
    void shouldReturnEmailAsUsername() {
        assertEquals("john.doe@mail.com", user.getUsername());
    }

    @Test
    void shouldAlwaysBeActive() {
        assertTrue(user.isAccountNonExpired());
        assertTrue(user.isAccountNonLocked());
        assertTrue(user.isCredentialsNonExpired());
        assertTrue(user.isEnabled());
    }

    @Test
    void lombokShouldGenerateEqualsAndToString() {
        User user2 = new User("123", "John", "Doe", "pass123",
                "john.doe@mail.com", "0600000000", role);
        assertEquals(user, user2);
        assertTrue(user.toString().contains("John"));
    }
}
