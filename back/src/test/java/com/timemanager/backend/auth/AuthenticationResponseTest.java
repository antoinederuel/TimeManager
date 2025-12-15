package com.timemanager.backend.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationResponseTest {

    @Test
    void lombokBuilderAndAccessorsWork() {
        AuthenticationResponse res = AuthenticationResponse.builder()
                .token("jwt-token-123")
                .build();

        assertEquals("jwt-token-123", res.getToken());
        assertTrue(res.toString().contains("jwt-token-123") || res.toString().contains("token"));

        AuthenticationResponse res2 = AuthenticationResponse.builder()
                .token("jwt-token-123")
                .build();
        assertEquals(res, res2);
    }
}

