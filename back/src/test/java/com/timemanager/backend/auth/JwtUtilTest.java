package com.timemanager.backend.auth;

import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.lang.reflect.Field;
import java.security.Key;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() throws Exception {
        jwtUtil = new JwtUtil();
        // generate a strong secret key and inject via reflection
        Key key = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256);
        String base64 = Base64.getEncoder().encodeToString(key.getEncoded());
        Field secretField = JwtUtil.class.getDeclaredField("secretKey");
        secretField.setAccessible(true);
        secretField.set(jwtUtil, base64);

        Field expField = JwtUtil.class.getDeclaredField("jwtExpiration");
        expField.setAccessible(true);
        expField.setLong(jwtUtil, 1000L * 60 * 60); // 1 hour
    }

    @Test
    void generateAndValidateToken() {
        UserDetails user = new User("alice@example.com", "pwd", List.of(new SimpleGrantedAuthority("USER")));
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", "u1");

        String token = jwtUtil.generateToken(claims, user);
        assertNotNull(token);

        assertEquals("alice@example.com", jwtUtil.extractUsername(token));
        assertEquals("u1", jwtUtil.extractUserId(token));
        assertTrue(jwtUtil.isTokenValid(token, user));
    }
}

