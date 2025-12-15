package com.timemanager.backend.clock;

import com.timemanager.backend.user.User;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * REST Controller responsible for handling clock-related HTTP requests.
 * Manages clock-in, clock-out, manual clock entries, and validation operations.
 */
@RestController // Indicates that this class is a REST controller that handles HTTP requests
@RequestMapping("/api/clocks") // Base URL path for all endpoints in this controller
@CrossOrigin(origins = "*") // Allows cross-origin requests from any domain
public class ClockController {

    // Service layer dependency that handles the business logic for clock operations
    private final ClockService clockService;

    /**
     * Constructor-based dependency injection for ClockService.
     * 
     * @param clockService The service that handles clock-related business logic
     */
    public ClockController(ClockService clockService) {
        this.clockService = clockService;
    }

    /**
     * Handles clock-in requests (automatic timestamp).
     * Records the time when a user starts their work.
     * 
     * @param user The authenticated user (automatically retrieved from Spring Security)
     * @return The created Clock entry with clock-in timestamp
     */
    @PostMapping("/in") // Maps HTTP POST requests to /api/clocks/in
    public ResponseEntity<Clock> clockIn(@AuthenticationPrincipal User user) {
        String userId = (user == null) ? null : user.getId();
        if (userId == null) {
            throw new IllegalArgumentException("User must be authenticated to clock in");
        }
        return ResponseEntity.ok(clockService.clockIn(userId));
    }

    /**
     * Handles clock-out requests (automatic timestamp).
     * Records the time when a user finishes their work.
     *
     * @param user The authenticated user (automatically retrieved from Spring Security)
     * @return The created Clock entry with clock-in timestamp
     */
    @PostMapping("/out") // Maps HTTP POST requests to /api/clocks/out
    public ResponseEntity<Clock> clockOut(@AuthenticationPrincipal User user) {
        String userId = (user == null) ? null : user.getId();
        if (userId == null) {
            throw new IllegalArgumentException("User must be authenticated to clock out");
        }
        return ResponseEntity.ok(clockService.clockOut(userId));
    }

    /**
     * Retrieves all clock entries for a specific user.
     * Provides a summary of all clock-in/clock-out records.
     * 
     * @param userId The ID of the user whose clock entries should be retrieved
     * @return List of all Clock entries for the specified user
     */
    @GetMapping("/users/{id}/summary") // Maps HTTP GET requests to /api/clocks/users/{id}/summary
    public ResponseEntity<List<Clock>> getClocksForUser(@PathVariable("id") String userId) {
        return ResponseEntity.ok(clockService.getClocksForUser(userId));
    }

    /**
     * Handles manual clock entry submission.
     * Allows users to manually enter clock-in and clock-out times with a justification.
     * The entry is automatically set to "Waiting" status for manager validation.
     * 
     * @param manualClockRequest DTO containing userId, clockIn, clockOut, and justification
     * @param user The authenticated user (automatically injected by Spring Security)
     * @return The created Clock entry with "Waiting" status
     */
    @PostMapping("/manual")
    public ResponseEntity<Clock> submitManualClock(
            @Valid @RequestBody ClockRequestDTO manualClockRequest,
            @AuthenticationPrincipal User user
    ) {
        String userId = (user == null) ? null : user.getId();
        if (userId == null) {
            throw new IllegalArgumentException("User must be authenticated to submit manual clock entries");
        }
        Clock clock = clockService.submitManualClock(
                userId,
                manualClockRequest.getClockIn(),
                manualClockRequest.getClockOut(),
                manualClockRequest.getJustification()
        );
        return ResponseEntity.ok(clock);
    }

    /**
     * Handles clock entry status validation by a manager.
     * Allows managers to approve (Validate) or reject (Refuse) clock entries.
     * 
     * @param clockId The ID of the clock entry to update
     * @param statusName The new status name ("Validate" or "Refuse")
     * @param manager The authenticated manager (automatically injected by Spring Security)
     * @return The updated Clock entry with the new status and validator information
     * @throws IllegalArgumentException if manager ID is not provided
     */
    @PutMapping("/{clockId}/status")
    public ResponseEntity<Clock> updateStatus(
            @PathVariable String clockId,
            @RequestParam String statusName,
            @AuthenticationPrincipal User manager
    ) {
        String managerId = (manager == null) ? null : manager.getId();
        // Verify that the user is authenticated
        if (managerId == null) {
            throw new IllegalArgumentException("User must be authenticated to validate clock entries");
        }

        Clock updatedClock = clockService.updateClockStatus(managerId, statusName, clockId);
        return ResponseEntity.ok(updatedClock);
    }

    @GetMapping("/manager/pending") // Maps HTTP GET requests to /api/clocks/manager/pending
    public ResponseEntity<List<Clock>> getPendingClocksForTeam(@AuthenticationPrincipal User manager) {

        String managerId = (manager == null) ? null : manager.getId();
        // Ensure the manager principal is present
        if (managerId == null) {
            throw new IllegalArgumentException("User must be authenticated to fetch pending clocks");
        }

        // L'ID du manager est directement extrait du token
        List<Clock> pendingClocks = clockService.getPendingClocksForTeam(managerId);

        return ResponseEntity.ok(pendingClocks);
    }
}