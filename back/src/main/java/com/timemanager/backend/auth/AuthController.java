package com.timemanager.backend.auth;

import java.security.Principal; // Tes
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST Controller responsible for handling authentication-related HTTP requests.
 * This controller manages the authentication endpoints for the application.
 */
@RestController // Indicates that this class is a REST controller that handles HTTP requests
@RequestMapping("/api/auth") // Base URL path for all endpoints in this controller
@CrossOrigin(origins = "*") // Allows cross-origin requests from any domain (useful for frontend apps)
@RequiredArgsConstructor // Lombok annotation that generates a constructor with required fields (final fields)
public class AuthController {

    // Service layer dependency that handles the business logic for authentication
    private final AuthenticationService service;

    /**
     * Handles user login requests.
     * Accepts user credentials and returns a JWT token if authentication is successful.
     *
     * @param request The authentication request containing user credentials (email and password)
     * @return ResponseEntity containing the authentication response with JWT token
     */
    @PostMapping("/login") // Maps HTTP POST requests to /api/auth/login
    public ResponseEntity<AuthenticationResponse> authenticate(
            @Valid @RequestBody AuthenticationRequest request // Automatically deserializes JSON request body to AuthenticationRequest object
    ) {
        // Delegates authentication logic to the service layer and wraps the response in a 200 OK response
        return ResponseEntity.ok(service.authenticate(request));
    }

    /**
     * Endpoint to change the authenticated user's password.
     * Requires the user to provide their current password for verification.
     *
     * @param request The change password request with current and new passwords
     * @param principal The authenticated user's details
     * @return ResponseEntity with success message or error
     */
    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            Principal principal
    ) {
        try {
            // Extract email from the authenticated user
            String email = principal.getName();

            // Call service to change password
            service.changePassword(email, request);

            return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Current password is incorrect"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "An error occurred while changing password"));
        }
    }
}