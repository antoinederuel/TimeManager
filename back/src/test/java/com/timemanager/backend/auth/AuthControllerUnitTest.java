package com.timemanager.backend.auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;

import java.security.Principal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthControllerUnitTest {

    private AuthenticationService service;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        service = mock(AuthenticationService.class);
        controller = new AuthController(service);
    }

    @Test
    void authenticateShouldReturnToken() {
        AuthenticationRequest req = AuthenticationRequest.builder().email("a@b.com").password("p").build();
        AuthenticationResponse resp = AuthenticationResponse.builder().token("t").build();
        when(service.authenticate(req)).thenReturn(resp);

        ResponseEntity<AuthenticationResponse> r = controller.authenticate(req);
        assertEquals(200, r.getStatusCodeValue());
        assertEquals("t", r.getBody().getToken());
    }

    @Test
    void changePasswordShouldReturnOkWhenSuccess() {
        ChangePasswordRequest req = new ChangePasswordRequest("old","NewPass1");
        Principal p = () -> "a@b.com";

        ResponseEntity<?> res = controller.changePassword(req, p);
        assertEquals(200, res.getStatusCodeValue());
        assertTrue(((Map)res.getBody()).get("message").toString().contains("Password changed"));
        verify(service).changePassword("a@b.com", req);
    }

    @Test
    void changePasswordShouldReturnUnauthorizedOnBadCredentials() {
        ChangePasswordRequest req = new ChangePasswordRequest("old","NewPass1");
        Principal p = () -> "a@b.com";
        doThrow(new BadCredentialsException("bad")).when(service).changePassword("a@b.com", req);

        ResponseEntity<?> res = controller.changePassword(req, p);
        assertEquals(401, res.getStatusCodeValue());
        assertTrue(((Map)res.getBody()).get("error").toString().contains("Current password is incorrect") || ((Map)res.getBody()).get("error").toString().contains("bad"));
    }

    @Test
    void changePasswordShouldReturn500OnGenericException() {
        ChangePasswordRequest req = new ChangePasswordRequest("old","NewPass1");
        Principal p = () -> "a@b.com";
        doThrow(new RuntimeException("boom")).when(service).changePassword("a@b.com", req);

        ResponseEntity<?> res = controller.changePassword(req, p);
        assertEquals(500, res.getStatusCodeValue());
        assertTrue(((Map)res.getBody()).get("error").toString().contains("An error occurred") || ((Map)res.getBody()).get("error").toString().contains("boom"));
    }
}

