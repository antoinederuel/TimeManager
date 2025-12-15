package com.timemanager.backend.user;

import com.timemanager.backend.role.Role;
import com.timemanager.backend.role.RoleRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

/**
 * Service class that handles all business logic related to user operations.
 * Manages user CRUD operations, password encryption, and role assignment.
 */
@Service // Marks this class as a Spring service component
public class UserService {

    // Repository dependencies for data access
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    
    // Password encoder for securely hashing passwords
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor-based dependency injection for repositories and password encoder.
     * 
     * @param userRepository Repository for user data operations
     * @param roleRepository Repository for role data operations
     * @param passwordEncoder Encoder for hashing passwords using BCrypt
     */
    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Retrieves all users in the system with pagination.
     *
     * @param page Page number
     * @param size Number of items per page
     * @return Page of User objects
     */
    public Page<User> getAllUsers(int page, int size){
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAll(pageable);
    }

    /**
     * Retrieves a specific user by their ID.
     * 
     * @param id The ID of the user to retrieve
     * @return The User object with the specified ID
     * @throws IllegalArgumentException if user is not found
     */
    public User getUserById(String id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found : " + id));
    }

    /**
     * Creates a new user account with the provided information.
     * Validates that the specified role exists, hashes the password, and saves the user.
     * 
     * @param userRequest DTO containing user information (firstName, lastName, email, password, phoneNumber, roleName)
     * @return The created User object
     * @throws RuntimeException if the specified role is not found
     */
    public User createUser(UserRequestDTO userRequest) {
        // Find and validate the role by name
        Role userRole = roleRepository.findByName(userRequest.getRoleName())
                .orElseThrow(() -> new RuntimeException("Error: Role '" + userRequest.getRoleName() + "' is not found."));

        // Create and populate the new user entity
        User user = new User();
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());
        user.setPhoneNumber(userRequest.getPhoneNumber());
        
        // Hash the password using BCrypt before storing it
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setRole(userRole);

        // Save and return the new user
        return userRepository.save(user);
    }

    /**
     * Updates an existing user's information.
     * Validates that the user and new role exist.
     * Only updates the password if a new one is provided (not null or empty).
     * 
     * @param id The ID of the user to update
     * @param userRequest DTO containing updated user information
     * @return The updated User object
     * @throws RuntimeException if user or role is not found
     */
    public User updateUser(String id, UserUpdateRequest userRequest) {
        // Find the user to update
        User userToUpdate = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        // Update user fields with new values
        userToUpdate.setFirstName(userRequest.getFirstName());
        userToUpdate.setLastName(userRequest.getLastName());
        userToUpdate.setEmail(userRequest.getEmail());
        userToUpdate.setPhoneNumber(userRequest.getPhoneNumber());

        // Save and return the updated user
        return userRepository.save(userToUpdate);
    }

    /**
     * Deletes a user by their ID.
     * 
     * @param id The ID of the user to delete
     */
    public void deleteUser(String id) {
        userRepository.deleteById(id);
    }

    public Page<User> searchUsers(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        // Si la requête est vide, retourner la pagination simple (tous les utilisateurs)
        if (query == null || query.trim().isEmpty()) {
            return userRepository.findAll(pageable);
        }

        // Sinon, appliquer la recherche sur les trois champs
        String search = query.trim(); // Utilisez la même chaîne pour les trois critères

        return userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                search, // Recherche dans FirstName
                search, // Recherche dans LastName
                search, // Recherche dans Email
                pageable
        );
    }
}
