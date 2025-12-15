package com.timemanager.backend.config;

import com.timemanager.backend.user.User;
import com.timemanager.backend.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityConfigTest {

    @Test
    void beansShouldWork() throws Exception {
        UserRepository repo = mock(UserRepository.class);
        SecurityConfig cfg = new SecurityConfig(repo);

        // password encoder
        PasswordEncoder encoder = cfg.passwordEncoder();
        assertNotNull(encoder);
        String encoded = encoder.encode("pass");
        assertTrue(encoder.matches("pass", encoded));

        // userDetailsService: when user exists
        User u = new User();
        u.setEmail("a@b.com");
        when(repo.findByEmail("a@b.com")).thenReturn(Optional.of(u));
        UserDetailsService uds = cfg.userDetailsService();
        UserDetails ud = uds.loadUserByUsername("a@b.com");
        assertEquals("a@b.com", ud.getUsername());

        // userDetailsService: when user missing => throw
        when(repo.findByEmail("x@y.com")).thenReturn(Optional.empty());
        UserDetailsService uds2 = cfg.userDetailsService();
        assertThrows(RuntimeException.class, () -> uds2.loadUserByUsername("x@y.com"));

        // authenticationProvider and authenticationManager bean creation (provider non null)
        AuthenticationProvider provider = cfg.authenticationProvider();
        assertNotNull(provider);
    }
}

