package com.timemanager.backend.clock;

import com.timemanager.backend.status.Status;
import com.timemanager.backend.user.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Clock entity data access operations.
 * Extends MongoRepository to provide CRUD operations and custom query methods
 * for interacting with the Clock collection in MongoDB.
 */
public interface ClockRepository extends MongoRepository<Clock,String> {
    
    /**
     * Finds all clock entries for a specific user.
     * 
     * @param userId The ID of the user whose clock entries should be retrieved
     * @return List of all Clock entries associated with the specified user ID
     */
    List<Clock> findByUserId(String userId);

    /**
     * Finds an active (open) clock entry for a user.
     * An active clock entry is one where the user has clocked in but hasn't clocked out yet.
     * This is useful to check if a user is currently working.
     * 
     * @param user The User object whose active clock entry should be found
     * @return Optional containing the active Clock entry if found, empty Optional otherwise
     */
    Optional<Clock> findByUserAndClockOutIsNull(User user);

    /**
     * Checks if a clock entry already exists for a user on a specific date.
     * This prevents duplicate clock entries for the same date.
     * 
     * @param user The User object to check
     * @param clockDate The date string to check for existing entries
     * @return true if a clock entry exists for the user on that date, false otherwise
     */
    boolean existsByUserAndClockDate(User user, String clockDate);

    List<Clock> findByUserIdAndClockInBetween(String id, LocalDateTime startDate, LocalDateTime endDate);

    List<Clock> findByUserInAndStatus(List<User> users, Status status);
}
