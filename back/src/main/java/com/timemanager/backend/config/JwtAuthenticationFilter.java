package com.timemanager.backend.config;

// ... (Imports) ...
import com.timemanager.backend.auth.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter that intercepts HTTP requests to validate JWT tokens.
 * Extends OncePerRequestFilter to ensure the filter is executed once per request.
 * This filter extracts the JWT token from the Authorization header, validates it,
 * and sets the authentication in the Spring Security context if valid.
 */
@Component // Marks this class as a Spring component to be auto-detected during classpath scanning
@RequiredArgsConstructor // Lombok annotation that generates a constructor with all final fields
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // Utility for JWT token operations (validation, extraction)
    private final JwtUtil jwtUtil;
    
    // Service to load user details from the database
    private final UserDetailsService userDetailsService;

    /**
     * Main filter method that processes each HTTP request.
     * Extracts and validates the JWT token, then authenticates the user if the token is valid.
     * 
     * @param request The incoming HTTP request
     * @param response The HTTP response
     * @param filterChain The filter chain to continue processing the request
     * @throws ServletException if a servlet error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Extract the Authorization header from the request
        final String authHeader = request.getHeader("Authorization");

        // If no Authorization header or doesn't start with "Bearer ", skip authentication
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract the JWT token by removing the "Bearer " prefix (7 characters)
        final String jwt = authHeader.substring(7);
        
        // Extract the username (email) from the JWT token
        final String userEmail = jwtUtil.extractUsername(jwt);

        // If email is present and user is not already authenticated
        if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Load user details from the database using the extracted email
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

            // Validate the JWT token against the user details
            if (jwtUtil.isTokenValid(jwt, userDetails)) {
                // Create an authentication token with user details and authorities
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null, // No credentials needed as token is already validated
                        userDetails.getAuthorities() // User's roles and permissions
                );
                
                // Set additional details from the request
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                
                // Set the authentication in the Spring Security context
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Continue the filter chain (proceed to the next filter or controller)
        filterChain.doFilter(request, response);
    }
}