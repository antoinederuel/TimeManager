package com.timemanager.backend.user;

import com.timemanager.backend.role.Role;
import com.timemanager.backend.role.RoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Captor
    private ArgumentCaptor<User> userCaptor;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, roleRepository, passwordEncoder);
    }

    @Test
    void getAllUsersShouldReturnPage() {
        Page<User> expected = new PageImpl<>(List.of(new User(), new User()));
        when(userRepository.findAll(PageRequest.of(2, 3))).thenReturn(expected);

        Page<User> result = userService.getAllUsers(2, 3);

        assertSame(expected, result);
        verify(userRepository).findAll(PageRequest.of(2, 3));
    }

    @Test
    void getUserByIdShouldReturnUserWhenFound() {
        User user = new User();
        user.setId("u1");
        when(userRepository.findById("u1")).thenReturn(Optional.of(user));

        User result = userService.getUserById("u1");

        assertEquals("u1", result.getId());
    }

    @Test
    void getUserByIdShouldThrowWhenNotFound() {
        when(userRepository.findById(anyString())).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> userService.getUserById("not-exist"));
        assertTrue(ex.getMessage().contains("User not found"));
    }

    @Test
    void createUserShouldSaveWithRoleAndEncodedPassword() {
        UserRequestDTO req = new UserRequestDTO();
        req.setFirstName("A");
        req.setLastName("B");
        req.setEmail("a@b.com");
        req.setPhoneNumber("+33000000000");
        req.setPassword("PlainPass1");
        req.setRoleName("USER");

        Role role = new Role("USER");
        when(roleRepository.findByName("USER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("PlainPass1")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User created = userService.createUser(req);

        verify(roleRepository).findByName("USER");
        verify(passwordEncoder).encode("PlainPass1");
        verify(userRepository).save(userCaptor.capture());

        User saved = userCaptor.getValue();
        assertEquals("A", saved.getFirstName());
        assertEquals("B", saved.getLastName());
        assertEquals("a@b.com", saved.getEmail());
        assertEquals("+33000000000", saved.getPhoneNumber());
        assertEquals("ENCODED", saved.getPassword());
        assertSame(role, saved.getRole());
        assertSame(saved, created);
    }

    @Test
    void createUserShouldThrowWhenRoleNotFound() {
        UserRequestDTO req = new UserRequestDTO();
        req.setRoleName("UNKNOWN");
        when(roleRepository.findByName("UNKNOWN")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.createUser(req));
        assertTrue(ex.getMessage().contains("is not found"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUserShouldSaveChanges() {
        User existing = new User();
        existing.setId("u2");
        existing.setFirstName("Old");
        existing.setLastName("Name");
        existing.setEmail("old@x.com");
        existing.setPhoneNumber("000");

        when(userRepository.findById("u2")).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        UserUpdateRequest req = new UserUpdateRequest();
        req.setFirstName("New");
        req.setLastName("Name2");
        req.setEmail("new@x.com");
        req.setPhoneNumber("111");

        User updated = userService.updateUser("u2", req);

        verify(userRepository).findById("u2");
        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();

        assertEquals("New", saved.getFirstName());
        assertEquals("Name2", saved.getLastName());
        assertEquals("new@x.com", saved.getEmail());
        assertEquals("111", saved.getPhoneNumber());
        assertSame(saved, updated);
    }

    @Test
    void updateUserShouldThrowWhenNotFound() {
        when(userRepository.findById("nope")).thenReturn(Optional.empty());

        UserUpdateRequest req = new UserUpdateRequest();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.updateUser("nope", req));
        assertTrue(ex.getMessage().contains("User not found"));
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUserShouldCallRepository() {
        doNothing().when(userRepository).deleteById("del");

        userService.deleteUser("del");

        verify(userRepository).deleteById("del");
    }

    @Test
    void searchUsersShouldReturnAllWhenQueryIsNull() {
        Page<User> expected = new PageImpl<>(List.of(new User()));
        when(userRepository.findAll(any(Pageable.class))).thenReturn(expected);

        Page<User> result = userService.searchUsers(null, 0, 10);

        assertSame(expected, result);
        verify(userRepository).findAll(PageRequest.of(0, 10));
    }

    @Test
    void searchUsersShouldReturnAllWhenQueryIsEmpty() {
        Page<User> expected = new PageImpl<>(List.of(new User()));
        when(userRepository.findAll(any(Pageable.class))).thenReturn(expected);

        Page<User> result = userService.searchUsers("   ", 1, 5);

        assertSame(expected, result);
        verify(userRepository).findAll(PageRequest.of(1, 5));
    }

    @Test
    void searchUsersShouldCallCustomRepositoryWhenQueryProvided() {
        Page<User> expected = new PageImpl<>(List.of(new User()));
        when(userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                eq("joe"), eq("joe"), eq("joe"), any(Pageable.class)
        )).thenReturn(expected);

        Page<User> result = userService.searchUsers("joe", 0, 20);

        assertSame(expected, result);
        verify(userRepository).findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                "joe", "joe", "joe", PageRequest.of(0, 20)
        );
    }
}
