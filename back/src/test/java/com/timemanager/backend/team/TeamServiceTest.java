package com.timemanager.backend.team;

import com.timemanager.backend.user.User;
import com.timemanager.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TeamService teamService;

    private User manager;
    private User member;
    private Team team;
    private TeamRequestDTO createRequest;
    private TeamUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        manager = new User();
        manager.setId("m1");
        manager.setFirstName("Alice");

        member = new User();
        member.setId("u1");
        member.setFirstName("Bob");

        team = new Team();
        team.setId("t1");
        team.setName("Dev Team");
        team.setManager(manager);
        // Utiliser ArrayList pour éviter UnsupportedOperationException
        team.setMembers(new ArrayList<>(List.of(member)));

        createRequest = new TeamRequestDTO();
        createRequest.setName("New Team");
        createRequest.setDescription("Description");
        createRequest.setManagerId("m1");
        createRequest.setMembers(List.of("u1"));

        updateRequest = new TeamUpdateRequest();
        updateRequest.setName("Updated Team");
        updateRequest.setDescription("Updated Description");
    }

    @Test
    void shouldGetAllTeamsWithPagination() {
        when(teamRepository.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(team)));

        var result = teamService.getAllTeams(0, 10);

        assertThat(result.getContent()).hasSize(1);
        verify(teamRepository).findAll(any(Pageable.class));
    }

    @Test
    void shouldGetTeamById() {
        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));

        Team found = teamService.getTeamById("t1");

        assertThat(found.getName()).isEqualTo("Dev Team");
    }

    @Test
    void shouldThrowWhenTeamNotFound() {
        when(teamRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> teamService.getTeamById("unknown"));
    }

    @Test
    void shouldCreateTeamSuccessfully() {
        when(userRepository.findById("m1")).thenReturn(Optional.of(manager));
        when(userRepository.findAllById(List.of("u1"))).thenReturn(List.of(member));
        when(teamRepository.save(any(Team.class))).thenReturn(team);

        Team created = teamService.createTeam(createRequest);

        assertThat(created.getManager().getId()).isEqualTo("m1");
        assertThat(created.getMembers()).hasSize(1);
        verify(teamRepository).save(any(Team.class));
    }

    @Test
    void shouldThrowIfManagerNotFoundOnCreate() {
        when(userRepository.findById("m1")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> teamService.createTeam(createRequest));
    }

    @Test
    void shouldUpdateTeamSuccessfully() {
        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(teamRepository.save(team)).thenReturn(team);

        Team updated = teamService.updateTeam("t1", updateRequest);

        assertThat(updated.getName()).isEqualTo("Updated Team");
        verify(teamRepository).save(team);
    }

    @Test
    void shouldThrowIfTeamNotFoundOnUpdate() {
        when(teamRepository.findById("unknown")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> teamService.updateTeam("unknown", updateRequest));
    }

    @Test
    void shouldDeleteTeamById() {
        doNothing().when(teamRepository).deleteById("t1");
        teamService.deleteTeam("t1");
        verify(teamRepository).deleteById("t1");
    }

    @Test
    void shouldGetTeamsByMemberId() {
        when(userRepository.findById("u1")).thenReturn(Optional.of(member));
        when(teamRepository.findByMembersId("u1")).thenReturn(List.of(team));

        var teams = teamService.getTeamsByMemberId("u1");

        assertThat(teams).hasSize(1);
        assertThat(teams.get(0).getId()).isEqualTo("t1");
    }

    @Test
    void shouldThrowIfMemberNotFound() {
        when(userRepository.findById("u1")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> teamService.getTeamsByMemberId("u1"));
    }

    @Test
    void shouldAddMemberToTeam() {
        User newMember = new User();
        newMember.setId("u2");
        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(userRepository.findById("u2")).thenReturn(Optional.of(newMember));
        when(teamRepository.save(any(Team.class))).thenReturn(team);

        Team updated = teamService.addMemberToTeam("t1", "u2");

        assertThat(updated.getMembers()).hasSize(2);
    }

    @Test
    void shouldNotAddDuplicateMember() {
        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(userRepository.findById("u1")).thenReturn(Optional.of(member));

        Team updated = teamService.addMemberToTeam("t1", "u1");

        assertThat(updated.getMembers()).hasSize(1);
    }

    @Test
    void shouldThrowIfTeamNotFoundOnAddMember() {
        when(teamRepository.findById("t1")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> teamService.addMemberToTeam("t1", "u1"));
    }

    @Test
    void shouldThrowIfUserNotFoundOnAddMember() {
        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(userRepository.findById("u2")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> teamService.addMemberToTeam("t1", "u2"));
    }

    @Test
    void shouldRemoveMemberFromTeam() {
        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(teamRepository.save(any(Team.class))).thenReturn(team);

        Team updated = teamService.removeMemberFromTeam("t1", "u1");

        assertThat(updated.getMembers()).isEmpty();
    }

    @Test
    void shouldNotChangeIfMemberNotInTeam() {
        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(teamRepository.save(any(Team.class))).thenAnswer(i -> i.getArgument(0));

        Team updated = teamService.removeMemberFromTeam("t1", "u2");
        assertThat(updated.getMembers()).hasSize(1);
    }

    @Test
    void shouldThrowIfTeamNotFoundOnRemoveMember() {
        when(teamRepository.findById("t1")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> teamService.removeMemberFromTeam("t1", "u1"));
    }

    @Test
    void shouldGetTeamMembersByManagerId() {
        when(userRepository.findById("m1")).thenReturn(Optional.of(manager));
        when(teamRepository.findByManagerId("m1")).thenReturn(List.of(team));

        var members = teamService.getTeamMembersByManagerId("m1");

        assertThat(members).hasSize(1);
        assertThat(members.get(0).getId()).isEqualTo("u1");
    }

    @Test
    void shouldThrowIfManagerNotFoundOnGetMembers() {
        when(userRepository.findById("m1")).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> teamService.getTeamMembersByManagerId("m1"));
    }

    @Test
    void shouldReturnEmptyListIfManagerHasNoTeams() {
        when(userRepository.findById("m1")).thenReturn(Optional.of(manager));
        when(teamRepository.findByManagerId("m1")).thenReturn(List.of());

        var members = teamService.getTeamMembersByManagerId("m1");
        assertThat(members).isEmpty();
    }

    @Test
    void shouldGetTeamsByManagerId() {
        when(userRepository.findById("m1")).thenReturn(Optional.of(manager));
        when(teamRepository.findByManagerId("m1")).thenReturn(List.of(team));

        var teams = teamService.getTeamsByManagerId("m1");

        assertThat(teams).hasSize(1);
        assertThat(teams.get(0).getId()).isEqualTo("t1");
    }
}
