package com.timemanager.backend.auth;

import com.timemanager.backend.user.User;
import com.timemanager.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationServiceTest {

    private UserRepository userRepository;
    private JwtUtil jwtUtil;
    private AuthenticationManager authenticationManager;
    private PasswordEncoder passwordEncoder;
    private AuthenticationService service;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        jwtUtil = mock(JwtUtil.class);
        authenticationManager = mock(AuthenticationManager.class);
        passwordEncoder = mock(PasswordEncoder.class);
        service = new AuthenticationService(userRepository, jwtUtil, authenticationManager, passwordEncoder);
    }

    @Test
    void authenticateShouldReturnTokenWhenOk() {
        AuthenticationRequest req = AuthenticationRequest.builder()
                .email("a@b.com")
                .password("pwd")
                .build();

        User user = new User();
        user.setId("u1");
        user.setEmail("a@b.com");
        user.setPassword("encoded");

        when(userRepository.findByEmail("a@b.com")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(anyMap(), eq(user))).thenReturn("jwt-token");

        AuthenticationResponse res = service.authenticate(req);
        assertEquals("jwt-token", res.getToken());

        verify(authenticationManager).authenticate(any());
        verify(userRepository).findByEmail("a@b.com");
    }

    @Test
    void authenticateShouldThrowWhenUserNotFound() {
        AuthenticationRequest req = AuthenticationRequest.builder()
                .email("x@y.com")
                .password("p")
                .build();

        when(userRepository.findByEmail("x@y.com")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.authenticate(req));
        assertTrue(ex.getMessage().contains("User not found"));
    }

    @Test
    void changePasswordShouldThrowOnBadCurrentPassword() {
        String email = "a@b.com";
        ChangePasswordRequest req = new ChangePasswordRequest("old","NewPass1");
        User user = new User();
        user.setEmail(email);
        user.setPassword("encodedOld");

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old","encodedOld")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> service.changePassword(email, req));
    }

    @Test
    void changePasswordShouldEncodeAndSaveWhenOk() {
        String email = "a@b.com";
        ChangePasswordRequest req = new ChangePasswordRequest("old","NewPass1");
        User user = new User();
        user.setEmail(email);
        user.setPassword("encodedOld");

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old","encodedOld")).thenReturn(true);
        when(passwordEncoder.encode("NewPass1")).thenReturn("encodedNew");

        service.changePassword(email, req);

        ArgumentCaptor<User> cap = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(cap.capture());
        assertEquals("encodedNew", cap.getValue().getPassword());
    }
}

