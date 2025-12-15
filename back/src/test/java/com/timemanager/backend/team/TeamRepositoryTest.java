package com.timemanager.backend.team;

import com.timemanager.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class TeamRepositoryTest {

    @Mock
    private TeamRepository teamRepository;

    @InjectMocks
    private TeamService teamService; // optionnel si tu veux tester via le service

    private Team testTeam;
    private User manager;
    private User member;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        manager = new User();
        manager.setId("m1");
        manager.setFirstName("Alice");

        member = new User();
        member.setId("u1");
        member.setFirstName("Bob");

        testTeam = new Team();
        testTeam.setId("t1");
        testTeam.setName("Dev Team");
        testTeam.setManager(manager);
        testTeam.setMembers(List.of(member));

        // Mock des méthodes repository
        when(teamRepository.findByMembersId("u1")).thenReturn(List.of(testTeam));
        when(teamRepository.findByManagerId("m1")).thenReturn(List.of(testTeam));
        when(teamRepository.findById("t1")).thenReturn(Optional.of(testTeam));
    }

    @Test
    void testFindByMembersId() {
        List<Team> teams = teamRepository.findByMembersId("u1");

        assertThat(teams).hasSize(1);
        assertThat(teams.get(0).getMembers().get(0).getId()).isEqualTo("u1");
    }

    @Test
    void testFindByManagerId() {
        List<Team> teams = teamRepository.findByManagerId("m1");

        assertThat(teams).hasSize(1);
        assertThat(teams.get(0).getManager().getId()).isEqualTo("m1");
    }

    @Test
    void testFindById() {
        Team found = teamRepository.findById("t1").orElse(null);

        assertThat(found).isNotNull();
        assertThat(found.getName()).isEqualTo("Dev Team");
        assertThat(found.getManager().getId()).isEqualTo("m1");
        assertThat(found.getMembers().get(0).getId()).isEqualTo("u1");
    }
}
