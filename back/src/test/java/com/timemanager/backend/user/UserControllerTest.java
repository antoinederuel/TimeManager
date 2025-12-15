package com.timemanager.backend.user;

import com.timemanager.backend.clock.Clock;
import com.timemanager.backend.clock.ClockService;
import com.timemanager.backend.role.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @Mock
    private ClockService clockService;

    @InjectMocks
    private UserController userController;

    private ObjectMapper objectMapper;

    private User testUser;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper();

        testUser = new User();
        testUser.setId("1");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setEmail("john.doe@example.com");

        // Ajouter un rôle pour éviter les NullPointerException lors de la sérialisation JSON
        Role role = new Role();
        role.setName("USER");
        testUser.setRole(role);
    }


    @Test
    void testGetAllUsers() throws Exception {
        // Ajout du rôle pour que la sérialisation JSON fonctionne
        Role role = new Role();
        role.setName("USER");
        testUser.setRole(role);

        // Mock du service
        when(userService.searchUsers(any(), anyInt(), anyInt()))
                .thenReturn(new PageImpl<>(List.of(testUser), PageRequest.of(0, 10), 1));

        // Exécution du test
        mockMvc.perform(get("/api/users")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                // Comme le controller renvoie un Page<User>, on peut accéder à content
                .andExpect(jsonPath("$.content[0].id").value("1"))
                .andExpect(jsonPath("$.content[0].firstName").value("John"))
                .andExpect(jsonPath("$.content[0].role.name").value("USER"));
    }


    @Test
    void testGetUserById() throws Exception {
        when(userService.getUserById("1")).thenReturn(testUser);

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void testCreateUser() throws Exception {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setFirstName("John");
        dto.setLastName("Doe");
        dto.setEmail("john.doe@example.com");
        dto.setPhoneNumber("0123456789");
        dto.setPassword("Password1");
        dto.setRoleName("USER");

        when(userService.createUser(any(UserRequestDTO.class))).thenReturn(testUser);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"));
    }

    @Test
    void testUpdateUser() throws Exception {
        UserUpdateRequest dto = new UserUpdateRequest();
        dto.setFirstName("JohnUpdated");
        dto.setLastName("DoeUpdated");
        dto.setEmail("john.updated@example.com");

        when(userService.updateUser(eq("1"), any(UserUpdateRequest.class))).thenReturn(testUser);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"));
    }

    @Test
    void testDeleteUser() throws Exception {
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User deleted successfully"));
    }

    @Test
    void testGetUserClocks() throws Exception {
        Clock clock = new Clock();
        clock.setId("101");
        when(clockService.getClocksForUser("1")).thenReturn(List.of(clock));

        mockMvc.perform(get("/api/users/1/clocks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("101"));
    }
}
