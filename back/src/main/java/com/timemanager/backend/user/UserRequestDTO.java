package com.timemanager.backend.user;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Data Transfer Object (DTO) for user-related requests.
 * This class is used to receive user data from the client for creating or updating users.
 * It separates the API layer from the internal User entity and allows for role assignment by name.
 */
@Data // Lombok annotation that generates getters, setters, toString, equals, and hashCode methods
public class UserRequestDTO {
    
    // User's first name
    @NotBlank(message = "First name is required")
    private String firstName;
    
    // User's last name
    @NotBlank(message = "Last name is required")
    private String lastName;
    
    // User's email address (used as username for authentication)
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid address")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;
    
    // User's phone number
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[+\\d]?(?:[\\d-\\s()]*)$", message = "Le numéro de téléphone contient des caractères invalides")
    private String phoneNumber;
    
    // User's password in plain text (will be hashed before storage using BCrypt)
    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).*$",
            message = "Password must contain at least one uppercase letter, one lowercase letter, and one digit"
    )
    private String password;
    
    // Name of the role to assign to the user (e.g., "USER", "MANAGER", "ADMIN")
    // The service layer will resolve this to the actual Role entity
    @NotBlank(message = "Role name is required")
    private String roleName;
}