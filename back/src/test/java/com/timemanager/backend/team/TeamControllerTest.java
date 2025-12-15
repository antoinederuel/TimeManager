package com.timemanager.backend.team;

import com.timemanager.backend.user.User;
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

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TeamControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TeamService teamService;

    @InjectMocks
    private TeamController teamController;

    private ObjectMapper objectMapper;

    private User testUser;
    private Team testTeam;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(teamController).build();
        objectMapper = new ObjectMapper();

        // Création du rôle
        Role role = new Role();
        role.setName("USER");

        // Création de l'utilisateur
        testUser = new User();
        testUser.setId("1");
        testUser.setFirstName("John");
        testUser.setLastName("Doe");
        testUser.setEmail("john.doe@example.com");
        testUser.setRole(role);

        // Création de l'équipe avec liste modifiable
        testTeam = new Team();
        testTeam.setId("101");
        testTeam.setName("Team A");
        testTeam.setDescription("Test team");
        testTeam.setManager(testUser);
        testTeam.setMembers(new ArrayList<>(List.of(testUser)));
    }

    @Test
    void testGetAllTeams() throws Exception {
        when(teamService.getAllTeams(anyInt(), anyInt()))
                .thenReturn(new PageImpl<>(List.of(testTeam), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/teams")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value("101"))
                .andExpect(jsonPath("$.content[0].name").value("Team A"))
                .andExpect(jsonPath("$.content[0].manager.role.name").value("USER"));
    }

    @Test
    void testGetTeamById() throws Exception {
        when(teamService.getTeamById("101")).thenReturn(testTeam);

        mockMvc.perform(get("/api/teams/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("101"))
                .andExpect(jsonPath("$.manager.role.name").value("USER"));
    }

    @Test
    void testCreateTeam() throws Exception {
        TeamRequestDTO dto = new TeamRequestDTO();
        dto.setName("Team A");
        dto.setDescription("Test team");
        dto.setManagerId("1");
        dto.setMembers(List.of("1"));

        when(teamService.createTeam(any(TeamRequestDTO.class))).thenReturn(testTeam);

        mockMvc.perform(post("/api/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("101"));
    }

    @Test
    void testUpdateTeam() throws Exception {
        TeamUpdateRequest dto = new TeamUpdateRequest();
        dto.setName("Team Updated");
        dto.setDescription("Updated description");

        when(teamService.updateTeam(any(), any(TeamUpdateRequest.class))).thenReturn(testTeam);

        mockMvc.perform(put("/api/teams/101")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("101"));
    }

    @Test
    void testDeleteTeam() throws Exception {
        mockMvc.perform(delete("/api/teams/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Team deleted successfully"));
    }

    @Test
    void testGetTeamsByMember() throws Exception {
        when(teamService.getTeamsByMemberId("1")).thenReturn(List.of(testTeam));

        mockMvc.perform(get("/api/teams/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("101"));
    }

    @Test
    void testGetTeamsByManager() throws Exception {
        when(teamService.getTeamsByManagerId("1")).thenReturn(List.of(testTeam));

        mockMvc.perform(get("/api/teams/manager/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("101"));
    }

    @Test
    void testAddMemberToTeam() throws Exception {
        when(teamService.addMemberToTeam("101", "1")).thenReturn(testTeam);

        mockMvc.perform(post("/api/teams/101/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("101"));
    }

    @Test
    void testRemoveMemberFromTeam() throws Exception {
        when(teamService.removeMemberFromTeam("101", "1")).thenReturn(testTeam);

        mockMvc.perform(delete("/api/teams/101/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("101"));
    }
}
