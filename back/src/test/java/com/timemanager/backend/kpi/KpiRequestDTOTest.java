package com.timemanager.backend.kpi;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class KpiRequestDTOTest {

    @Test
    void lombokAccessorsWork() {
        KpiRequestDTO dto = new KpiRequestDTO();
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,12,31,23,59);
        dto.setStartDate(start);
        dto.setEndDate(end);
        dto.setTeamId("t1");
        dto.setUserId("u1");
        dto.setRole("MANAGER");

        assertEquals(start, dto.getStartDate());
        assertEquals(end, dto.getEndDate());
        assertEquals("t1", dto.getTeamId());
        // Note: field name in DTO is UserId (capital U) -> Lombok generates getUserId()
        assertEquals("u1", dto.getUserId());
        assertEquals("MANAGER", dto.getRole());

        KpiRequestDTO dto2 = new KpiRequestDTO();
        dto2.setStartDate(start);
        dto2.setEndDate(end);
        dto2.setTeamId("t1");
        dto2.setUserId("u1");
        dto2.setRole("MANAGER");

        assertEquals(dto, dto2);
        assertTrue(dto.toString().contains("t1") || dto.toString().contains("u1") || dto.toString().contains("MANAGER"));
    }
}

