package com.timemanager.backend.kpi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KpiControllerTest {

    private KpiService kpiService;
    private KpiController controller;

    @BeforeEach
    void setUp() {
        kpiService = mock(KpiService.class);
        controller = new KpiController(kpiService);
    }

    private KpiRequestDTO makeDto() {
        KpiRequestDTO dto = new KpiRequestDTO();
        dto.setStartDate(LocalDateTime.of(2025,1,1,0,0));
        dto.setEndDate(LocalDateTime.of(2025,1,31,23,59));
        dto.setTeamId("t1");
        dto.setUserId("u1");
        return dto;
    }

    @Test
    void controllerDelegatesToService() {
        KpiRequestDTO dto = makeDto();

        when(kpiService.getTotalHoursPerUser(any(), any(), any())).thenReturn(Map.of("u1", 8.0));
        when(kpiService.getAverageWeekdayHoursPerUser(any(), any(), any())).thenReturn(Map.of("u1", 7.5));
        when(kpiService.getDaysPresentPerUser(any(), any(), any())).thenReturn(Map.of("u1", 20L));
        when(kpiService.getDaysAbsentPerUser(any(), any(), any())).thenReturn(Map.of("u1", 1L));
        when(kpiService.getPresenceRatePerUser(any(), any(), any())).thenReturn(Map.of("u1", 95.0));
        when(kpiService.getDaysLatePerUser(any(), any(), any())).thenReturn(Map.of("u1", 2L));
        when(kpiService.getTotalLatenessMinutesPerUser(any(), any(), any())).thenReturn(Map.of("u1", 15.0));
        when(kpiService.getAverageLatenessPerUser(any(), any(), any())).thenReturn(Map.of("u1", 5.0));
        when(kpiService.getDaysWithOvertimePerUser(any(), any(), any())).thenReturn(Map.of("u1", 3L));
        when(kpiService.getOvertimeHoursPerUser(any(), any(), any())).thenReturn(Map.of("u1", 4.0));
        when(kpiService.getOvertimeRatioPerUser(any(), any(), any())).thenReturn(Map.of("u1", 10.0));
        when(kpiService.getTopUsersByHours(any(), any(), any(), anyInt())).thenReturn(List.of(Map.of("u1", 80)));
        when(kpiService.getBottomUsersByHours(any(), any(), any(), anyInt())).thenReturn(List.of(Map.of("u1", 10)));
        when(kpiService.getTopUsersByPresence(any(), any(), any(), anyInt())).thenReturn(List.of(Map.of("u1", 99)));
        when(kpiService.getBottomUsersByPresence(any(), any(), any(), anyInt())).thenReturn(List.of(Map.of("u1", 50)));

        // team endpoints
        when(kpiService.getTotalHoursPerTeam(any(), any(), any())).thenReturn(Map.of("t1", 160.0));
        when(kpiService.getAverageHoursPerTeam(any(), any(), any())).thenReturn(Map.of("t1", 8.0));
        when(kpiService.getPresenceRatePerTeam(any(), any(), any())).thenReturn(Map.of("t1", 95.0));
        when(kpiService.getAvgLatenessPerTeam(any(), any(), any())).thenReturn(Map.of("t1", 4.0));
        when(kpiService.getOvertimePerTeam(any(), any(), any())).thenReturn(Map.of("t1", 10.0));
        when(kpiService.getDaysLatePerTeam(any(), any(), any())).thenReturn(Map.of("t1", 1.0));
        when(kpiService.getTopTeamsByHours(any(), any(), any(), anyInt())).thenReturn(List.of(Map.of("t1", 160)));
        when(kpiService.getBottomTeamsByHours(any(), any(), any(), anyInt())).thenReturn(List.of(Map.of("t1", 40)));
        when(kpiService.topTeamsByPunctuality(any(), any(), any(), anyInt())).thenReturn(List.of(Map.of("t1", 99)));
        when(kpiService.bottomTeamsByPunctuality(any(), any(), any(), anyInt())).thenReturn(List.of(Map.of("t1", 50)));

        // user endpoints
        when(kpiService.getTotalHours(any(), any(), any())).thenReturn(160.0);
        when(kpiService.getAverageHoursPerDay(any(), any(), any())).thenReturn(8.0);
        when(kpiService.getDaysPresentForUser(any(), any(), any())).thenReturn(20L);
        when(kpiService.getDaysAbsentForUser(any(), any(), any())).thenReturn(1L);
        when(kpiService.getPresenceRateForUser(any(), any(), any())).thenReturn(95.0);
        when(kpiService.getDaysLateForUser(any(), any(), any())).thenReturn(2L);
        when(kpiService.getTotalLatenessMinutesForUser(any(), any(), any())).thenReturn(15.0);
        when(kpiService.getAverageLatenessForUser(any(), any(), any())).thenReturn(5.0);
        when(kpiService.getDaysWithOvertimeForUser(any(), any(), any())).thenReturn(3L);
        when(kpiService.getOvertimeHoursForUser(any(), any(), any())).thenReturn(4.0);

        // additional endpoints (correct types)
        when(kpiService.getTotalHoursPerDay(any(), any(), any())).thenReturn(Map.of(LocalDate.of(2025,1,1), 8.0));
        when(kpiService.getTotalHoursForWeek(any(), any(), any())).thenReturn(Map.of(1, 40.0));
        when(kpiService.getLatenessPercentagePerDay(any(), any(), any())).thenReturn(Map.of(LocalDate.of(2025,1,1), 2.5));
        when(kpiService.getDaysWorkedLessThan7HoursPerTeam(any(), any(), any())).thenReturn(Map.of("t1", 5.0));

        // invoke many endpoints to increase coverage
        assertEquals(Map.of("u1", 8.0), controller.totalHoursPerUser(dto));
        assertEquals(Map.of("u1", 7.5), controller.avgHoursPerDayPerUser(dto));
        assertEquals(Map.of("u1", 20L), controller.daysPresentPerUser(dto));
        assertEquals(Map.of("u1", 1L), controller.daysAbsentPerUser(dto));
        assertEquals(Map.of("u1", 95.0), controller.presenceRatePerUser(dto));
        assertEquals(Map.of("u1", 2L), controller.daysLatePerUser(dto));
        assertEquals(Map.of("u1", 15.0), controller.totalLatenessMinutesPerUser(dto));
        assertEquals(Map.of("u1", 5.0), controller.avgLatenessPerUser(dto));
        assertEquals(Map.of("u1", 3L), controller.daysWithOvertimePerUser(dto));
        // corrected: overtime per user
        assertEquals(Map.of("u1", 4.0), controller.overtimePerUser(dto));
        assertEquals(Map.of("u1", 10.0), controller.overtimeRatioPerUser(dto));

        assertEquals(List.of(Map.of("u1", 80)), controller.topUsersByHours(dto));
        assertEquals(List.of(Map.of("u1", 10)), controller.bottomUsersByHours(dto));
        assertEquals(List.of(Map.of("u1", 99)), controller.topUsersByPresence(dto));
        assertEquals(List.of(Map.of("u1", 50)), controller.bottomUsersByPresence(dto));

        assertEquals(Map.of("t1", 160.0), controller.totalHoursPerTeam(dto));
        assertEquals(Map.of("t1", 8.0), controller.avgHoursPerTeam(dto));
        assertEquals(Map.of("t1", 95.0), controller.presenceRatePerTeam(dto));
        assertEquals(Map.of("t1", 4.0), controller.avgLatenessPerTeam(dto));
        assertEquals(Map.of("t1", 10.0), controller.overtimePerTeam(dto));
        assertEquals(Map.of("t1", 1.0), controller.daysLatePerTeam(dto));
        assertEquals(List.of(Map.of("t1", 160)), controller.topTeamsByHours(dto));
        assertEquals(List.of(Map.of("t1", 40)), controller.bottomTeamsByHours(dto));
        assertEquals(List.of(Map.of("t1", 99)), controller.topTeamsByPunctuality(dto));
        assertEquals(List.of(Map.of("t1", 50)), controller.bottomTeamsByPunctuality(dto));

        assertEquals(160.0, controller.totalHours(dto));
        assertEquals(8.0, controller.avgHoursPerDay(dto));
        assertEquals(20L, controller.daysPresent(dto));
        assertEquals(1L, controller.daysAbsent(dto));
        assertEquals(95.0, controller.presenceRate(dto));
        assertEquals(2L, controller.daysLate(dto));
        assertEquals(15.0, controller.totalLatenessMinutes(dto));
        assertEquals(5.0, controller.avgLateness(dto));
        assertEquals(3L, controller.daysWithOvertime(dto));
        // corrected: overtime for user
        assertEquals(4.0, controller.overtime(dto));

        // dashboard & panels
        Map<String, Object> dashboard = controller.getDashboardData(dto);
        assertEquals(160.0, dashboard.get("totalHours"));
        assertEquals(4.0, dashboard.get("totalOvertime"));

        Map<String, Object> panelNoTeam = controller.getPanelManagerNoTeamData(dto);
        assertEquals(Map.of("t1", 1.0), panelNoTeam.get("daysLatePerTeam"));
        assertEquals(Map.of("t1", 10.0), panelNoTeam.get("totalOvertimePerTeam"));
        assertEquals(Map.of("t1", 5.0), panelNoTeam.get("daysWorkedLessThan7Hours"));

        Map<String, Object> panelTeam = controller.getPanelManagerTeamData(dto);
        assertEquals(Map.of("u1", 8.0), panelTeam.get("totalHoursPerUser"));
        assertEquals(Map.of("u1", 95.0), panelTeam.get("presenceRatePerUser"));

        Map<String, Object> panelUser = controller.getPanelUserData(dto);
        assertEquals(160.0, panelUser.get("totalHoursMonth"));
        assertEquals(40.0, panelUser.get("totalHoursWeek"));
        assertEquals(2.5, panelUser.get("latenessPercentagePerDay"));
    }
}
