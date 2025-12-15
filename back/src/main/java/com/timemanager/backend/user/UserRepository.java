package com.timemanager.backend.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

/**
 * Repository interface for User entity data access operations.
 * Extends MongoRepository to provide CRUD operations and custom query methods
 * for interacting with the User collection in MongoDB.
 */
public interface UserRepository extends MongoRepository<User, String> {
    
    /**
     * Finds a user by their email address.
     * This method is primarily used during authentication to retrieve user credentials
     * and for ensuring email uniqueness during user registration.
     * 
     * @param email The email address of the user to find
     * @return Optional containing the User if found, empty Optional otherwise
     */
    Optional<User> findByEmail(String email);

    Page<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String firstName,
            String lastName,
            String email,
            Pageable pageable
    );
}
