package com.timemanager.backend.team;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TeamRequestDTOTest {

    @Test
    void lombokAccessorsWork() {
        TeamRequestDTO dto = new TeamRequestDTO();
        dto.setName("Dev Team");
        dto.setDescription("Team responsible for development");
        dto.setManagerId("m1");
        dto.setMembers(List.of("u1","u2"));

        assertEquals("Dev Team", dto.getName());
        assertEquals("Team responsible for development", dto.getDescription());
        assertEquals("m1", dto.getManagerId());
        assertEquals(List.of("u1","u2"), dto.getMembers());

        TeamRequestDTO dto2 = new TeamRequestDTO();
        dto2.setName("Dev Team");
        dto2.setDescription("Team responsible for development");
        dto2.setManagerId("m1");
        dto2.setMembers(List.of("u1","u2"));

        assertEquals(dto, dto2);
        assertTrue(dto.toString().contains("Dev Team") || dto.toString().contains("m1"));
    }
}

