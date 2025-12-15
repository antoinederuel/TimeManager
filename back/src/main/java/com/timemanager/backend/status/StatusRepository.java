package com.timemanager.backend.status;

import com.timemanager.backend.role.Role;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.Optional;

/**
 * Repository interface for Status entity data access operations.
 * Extends MongoRepository to provide CRUD operations and custom query methods
 * for interacting with the Status collection in MongoDB.
 */
public interface StatusRepository extends MongoRepository<Status, String> {
    
    /**
     * Finds a status by its name using case-insensitive regex matching.
     * Uses MongoDB's regex query with the 'i' option for case-insensitive search.
     * This method is used to retrieve statuses for clock entry validation workflows.
     * 
     * @param name The name of the status to find (e.g., "Waiting", "Validate", "Refuse")
     * @return Optional containing the Status if found, empty Optional otherwise
     */
    @Query("{ 'name' : { $regex: ?0, $options: 'i' } }") // MongoDB regex query for case-insensitive search
    Optional<Status> findByName(String name);
}
