package com.timemanager.backend.auth;

// ... (Imports io.jsonwebtoken, springframework.beans.factory.annotation, etc.) ...
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Utility service for handling JWT (JSON Web Token) operations.
 * Provides methods for token generation, validation, and claim extraction.
 */
@Service // Marks this class as a Spring service component
public class JwtUtil {

    // Secret key used to sign JWT tokens, injected from application.properties
    @Value("${application.security.jwt.secret-key}")
    private String secretKey;
    
    // Token expiration time in milliseconds, injected from application.properties
    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Generates a JWT token for the given user without additional claims.
     * 
     * @param userDetails The user details for whom the token is generated
     * @return The generated JWT token as a String
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Generates a JWT token with custom claims for the given user.
     *
     * @param extraClaims Additional custom claims to include in the token
     * @param userDetails The user details for whom the token is generated
     * @return The generated JWT token as a String
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .setSubject(userDetails.getUsername()) // Set the subject (usually username/email)
                .setIssuedAt(new Date(System.currentTimeMillis())) // Set token creation time
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration)) // Set expiration time
                .addClaims(extraClaims) // Add custom claims to the token (USE addClaims instead of setClaims)
                .signWith(getSignInKey(), SignatureAlgorithm.HS256) // Sign the token with HS256 algorithm
                .compact(); // Build and serialize the token
    }
    
    /**
     * Validates if a JWT token is valid for the given user.
     * Checks if the username matches and if the token hasn't expired.
     * 
     * @param token The JWT token to validate
     * @param userDetails The user details to validate against
     * @return true if the token is valid, false otherwise
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }
    
    /**
     * Extracts the username (subject) from the JWT token.
     * 
     * @param token The JWT token from which to extract the username
     * @return The username contained in the token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts the user ID from the JWT token.
     *
     * @param token The JWT token from which to extract the user ID
     * @return The user ID contained in the token
     */
    public String extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", String.class));
    }
    
    /**
     * Retrieves the signing key used to sign and verify JWT tokens.
     * Decodes the base64-encoded secret key from application properties.
     * 
     * @return The signing Key object
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    /**
     * Generic method to extract a specific claim from the JWT token.
     * 
     * @param token The JWT token from which to extract the claim
     * @param claimsResolver Function to resolve the desired claim from the Claims object
     * @param <T> The type of the claim to extract
     * @return The extracted claim value
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parserBuilder().setSigningKey(getSignInKey()).build().parseClaimsJws(token).getBody();
        return claimsResolver.apply(claims);
    }
    
    /**
     * Checks if the JWT token has expired.
     * 
     * @param token The JWT token to check
     * @return true if the token has expired, false otherwise
     */
    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }
}