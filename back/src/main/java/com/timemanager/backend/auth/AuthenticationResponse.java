package com.timemanager.backend.auth;

import lombok.Builder;
import lombok.Data;

/**
 * Data Transfer Object (DTO) that represents an authentication response.
 * This class is used to send the JWT token back to the client after successful authentication.
 */
@Data // Lombok annotation that generates getters, setters, toString, equals, and hashCode methods
@Builder // Lombok annotation that implements the Builder pattern for object creation
public class AuthenticationResponse {
    
    // JWT (JSON Web Token) that will be used by the client for subsequent authenticated requests
    private String token;
}