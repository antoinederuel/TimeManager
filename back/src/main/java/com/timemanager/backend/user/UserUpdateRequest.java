package com.timemanager.backend.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequest {
    private String firstName;
    private String lastName;

    @Pattern(regexp = "^[+\\d]?(?:[\\d-\\s()]*)$", message = "Invalid Phone Number")
    private String phoneNumber;

    @Email(message = "Email must be a valid address")
    private String email;
}
