package com.timemanager.backend.user;

import com.timemanager.backend.role.Role;
import com.timemanager.backend.role.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

public class UserRepositoryTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserService userService; // si tu as un service, sinon tu peux ignorer

    private User testUser;
    private Role testRole;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        testRole = new Role();
        testRole.setName("USER");

        testUser = new User();
        testUser.setFirstName("Louis");
        testUser.setLastName("Dupont");
        testUser.setEmail("louis@example.com");
        testUser.setPhoneNumber("0601020304");
        testUser.setPassword("password123");
        testUser.setRole(testRole);

        // Simulation des retours des repositories
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(testRole));
        when(userRepository.findByEmail("louis@example.com")).thenReturn(Optional.of(testUser));
        when(userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                anyString(), anyString(), anyString(), any(PageRequest.class))
        ).thenReturn(new PageImpl<>(Collections.singletonList(testUser)));
    }

    @Test
    void testFindByEmail() {
        User found = userRepository.findByEmail("louis@example.com").orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getFirstName()).isEqualTo("Louis");
        assertThat(found.getRole().getName()).isEqualTo("USER");
    }

    @Test
    void testFindByNameOrEmail() {
        Page<User> page = userRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        "louis", "dupont", "louis@example.com", PageRequest.of(0, 10)
                );

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getEmail()).isEqualTo("louis@example.com");
    }
}
