package com.timemanager.backend.clock;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Data Transfer Object (DTO) for clock-related requests.
 * This class is used to receive clock data from the client in various scenarios:
 * - Automatic clock-in/clock-out (uses only userId)
 * - Manual clock entry submission (uses userId, clockIn, clockOut, justification)
 * - Status validation by manager (uses managerId)
 */
@Data // Lombok annotation that generates getters, setters, toString, equals, and hashCode methods
public class ClockRequestDTO {
    
    // ID of the user who is clocking in/out or submitting a manual entry
    private String userId;
    
    // Clock-in timestamp (used for manual clock entry submission)
    @PastOrPresent( message = "Clock-in timestamp must be in the past or present")
    private LocalDateTime clockIn;
    
    // Clock-out timestamp (used for manual clock entry submission)
    @PastOrPresent( message = "Clock-out timestamp must be in the past or present")
    private LocalDateTime clockOut;
    
    // Justification or comment explaining the clock entry (required for manual entries)
    @NotBlank(message = "Justification is required")
    @Size(max = 500, message = "Justification must not exceed 500 characters")
    private String justification;
    
    // ID of the manager who is validating a clock entry (used for status updates)
    // NOTE: managerId isn't required for manual submission; validation happens in controller flow
    private String managerId;
}