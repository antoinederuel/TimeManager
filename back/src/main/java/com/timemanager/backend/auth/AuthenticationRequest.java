package com.timemanager.backend.auth;

import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object (DTO) that represents an authentication request.
 * This class is used to receive user credentials from the client during login.
 */
@Data // Lombok annotation that generates getters, setters, toString, equals, and hashCode methods
@Builder // Lombok annotation that implements the Builder pattern for object creation
public class AuthenticationRequest {
    
    // User's email address used as the username for authentication
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid address")
    private String email;
    
    // User's password in plain text (will be compared with the hashed password in database)
    @NotBlank(message = "Password is required")
    private String password;
}