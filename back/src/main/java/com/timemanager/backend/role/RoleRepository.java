package com.timemanager.backend.role;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

/**
 * Repository interface for Role entity data access operations.
 * Extends MongoRepository to provide CRUD operations and custom query methods
 * for interacting with the Role collection in MongoDB.
 */
public interface RoleRepository extends MongoRepository<Role, String> {
    
    /**
     * Finds a role by its name.
     * This method is used to retrieve roles for user assignment and authorization checks.
     * 
     * @param name The name of the role to find (e.g., "USER", "MANAGER", "ADMIN")
     * @return Optional containing the Role if found, empty Optional otherwise
     */
    Optional<Role> findByName(String name);
}