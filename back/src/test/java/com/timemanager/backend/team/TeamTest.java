package com.timemanager.backend.team;

import com.timemanager.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ✅ Tests unitaires pour l'entité Team.
 * Vérifie Lombok et cohérence des données.
 */
class TeamTest {

    private Team team;
    private User manager;
    private User member1;

    @BeforeEach
    void setUp() {
        manager = new User();
        manager.setFirstName("Alice");
        manager.setEmail("alice@mail.com");

        member1 = new User();
        member1.setFirstName("Bob");
        member1.setEmail("bob@mail.com");

        team = new Team();
        team.setId("team123");
        team.setName("Dev Team");
        team.setDescription("Team of developers");
        team.setManager(manager);
        team.setMembers(List.of(member1));
    }

    @Test
    void shouldHaveCorrectManagerAndMembers() {
        assertEquals("Alice", team.getManager().getFirstName());
        assertEquals(1, team.getMembers().size());
        assertEquals("Bob", team.getMembers().get(0).getFirstName());
    }

    @Test
    void lombokShouldGenerateEqualsAndToString() {
        Team anotherTeam = new Team("team123", "Dev Team", "Team of developers", manager, List.of(member1));
        assertEquals(team, anotherTeam);
        assertTrue(team.toString().contains("Dev Team"));
    }
}
