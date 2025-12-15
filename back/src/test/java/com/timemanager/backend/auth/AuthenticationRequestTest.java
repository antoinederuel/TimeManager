package com.timemanager.backend.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationRequestTest {

    @Test
    void lombokBuilderAndAccessorsWork() {
        AuthenticationRequest req = AuthenticationRequest.builder()
                .email("alice@example.com")
                .password("Secret123")
                .build();

        assertEquals("alice@example.com", req.getEmail());
        assertEquals("Secret123", req.getPassword());
        assertTrue(req.toString().contains("alice@example.com") || req.toString().contains("Secret123"));

        AuthenticationRequest req2 = AuthenticationRequest.builder()
                .email("alice@example.com")
                .password("Secret123")
                .build();
        assertEquals(req, req2);
    }
}

