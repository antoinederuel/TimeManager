package com.timemanager.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBadCredentials() {
        BadCredentialsException ex = new BadCredentialsException("bad creds");
        var resp = handler.handleBadCredentials(ex);
        assertEquals(401, resp.getStatusCode().value());
        assertEquals(Map.of("error", "bad creds"), resp.getBody());
    }

    @Test
    void handleUserNotFound() {
        UsernameNotFoundException ex = new UsernameNotFoundException("not found");
        var resp = handler.handleUserNotFound(ex);
        assertEquals(404, resp.getStatusCode().value());
        assertEquals(Map.of("error", "not found"), resp.getBody());
    }

    @Test
    void handleIllegalArgument() {
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        var resp = handler.handleIllegalArgument(ex);
        assertEquals(400, resp.getStatusCode().value());
        assertEquals(Map.of("error", "bad arg"), resp.getBody());
    }

    @Test
    void handleRuntime() {
        RuntimeException ex = new RuntimeException("boom");
        var resp = handler.handleRuntimeException(ex);
        assertEquals(500, resp.getStatusCode().value());
        assertEquals(Map.of("error", "boom"), resp.getBody());
    }

    @Test
    void handleGeneric() {
        Exception ex = new Exception("uh oh");
        var resp = handler.handleGenericException(ex);
        assertEquals(500, resp.getStatusCode().value());
        var body = resp.getBody();
        assertNotNull(body);
        String err = String.valueOf(body.get("error"));
        assertTrue(err.contains("An unexpected error occurred"));
    }

    @Test
    void handleValidationExceptions() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        var binding = new BeanPropertyBindingResult(new Object(), "obj");
        binding.addError(new FieldError("obj", "field1", "must not be blank"));
        when(ex.getBindingResult()).thenReturn(binding);

        var resp = handler.handleValidationExceptions(ex);
        assertEquals(400, resp.getStatusCode().value());
        var body = resp.getBody();
        assertNotNull(body);
        assertEquals("must not be blank", body.get("field1"));
    }
}
