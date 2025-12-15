package com.timemanager.backend.auth;

import com.timemanager.backend.user.User;
import com.timemanager.backend.user.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.tomcat.util.net.openssl.ciphers.Authentication;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service responsible for handling authentication operations.
 * Implements LogoutHandler to provide custom logout functionality.
 */
@Service // Marks this class as a Spring service component for business logic
@RequiredArgsConstructor // Lombok annotation that generates a constructor with all final fields
public class AuthenticationService implements LogoutHandler {

    // Repository to interact with user data in MongoDB
    private final UserRepository userRepository;
    
    // Utility class for JWT token generation and validation
    private final JwtUtil jwtUtil;
    
    // Spring Security's authentication manager to verify user credentials
    private final AuthenticationManager authenticationManager;

    // Password encoder for hashing and verifying passwords
    private final PasswordEncoder passwordEncoder;

    /**
     * Authenticates a user based on email and password, then generates a JWT token.
     * 
     * @param request The authentication request containing user credentials
     * @return AuthenticationResponse containing the generated JWT token
     * @throws RuntimeException if user is not found after successful authentication
     */
    public AuthenticationResponse authenticate(AuthenticationRequest request) {

        // Step 1: Attempt to authenticate the user (verifies the hashed password)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Step 2: If authentication succeeds, retrieve the User object from database
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found after successful authentication"));

        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("userId", user.getId());

        // Step 3: Generate the JWT token for the authenticated user
        String jwtToken = jwtUtil.generateToken(extraClaims,user);

        // Build and return the authentication response with the JWT token
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .build();
    }

    /**
     * Handles user logout requests.
     * Currently implements a basic logout mechanism.
     * In production, this could be extended to implement token blacklisting 
     * by storing invalidated tokens in a database or cache.
     * 
     * @param request The HTTP request containing the Authorization header
     * @param response The HTTP response
     * @param authentication The Spring Security authentication object
     */
    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, org.springframework.security.core.Authentication authentication) {
        // Extract the Authorization header from the incoming request
        final String authHeader = request.getHeader("Authorization");

        // If no Authorization header exists or doesn't start with "Bearer ", exit early
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }

        // Note: Although we don't currently use a token blacklist,
        // this is where you could invalidate a token by storing it in a database or cache.
        // For this project, client-side token deletion is sufficient, but this method
        // allows for implementing a server-side token invalidation mechanism if needed later.

        // Example implementation with token blacklist (currently commented out):
        // Extract the JWT token from the header (remove "Bearer " prefix):
        // String jwt = authHeader.substring(7);
        // Clear the security context to remove authentication:
        // SecurityContextHolder.clearContext();
        // Add token to blacklist to prevent further use:
        // tokenBlacklist.add(jwt);
    }


    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadCredentialsException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));

        userRepository.save(user);
    }
}