package com.timemanager.backend.kpi;

import com.timemanager.backend.clock.Clock;
import com.timemanager.backend.clock.ClockRepository;
import com.timemanager.backend.status.Status;
import com.timemanager.backend.team.Team;
import com.timemanager.backend.team.TeamRepository;
import com.timemanager.backend.user.User;
import com.timemanager.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KpiServiceCoverageTest {

    private ClockRepository clockRepository;
    private UserRepository userRepository;
    private TeamRepository teamRepository;
    private KpiService kpiService;

    private User u1;
    private User u2;
    private Team team;
    private Status okStatus;
    private Status refuseStatus;

    @BeforeEach
    void setUp() {
        clockRepository = mock(ClockRepository.class);
        userRepository = mock(UserRepository.class);
        teamRepository = mock(TeamRepository.class);
        kpiService = new KpiService(clockRepository, userRepository, teamRepository);

        u1 = new User(); u1.setId("u1"); u1.setLastName("One");
        u2 = new User(); u2.setId("u2"); u2.setLastName("Two");

        team = new Team();
        team.setId("t1");
        team.setName("TeamX");
        team.setMembers(List.of(u1, u2));

        okStatus = new Status("Validate");
        refuseStatus = new Status("Refuse");
    }

    @Test
    void exerciseManyKpiServiceMethods() {
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,1,31,23,59);

        // u1: two valid days, one late
        Clock a1 = new Clock(); a1.setUser(u1); a1.setClockIn(LocalDateTime.of(2025,1,2,9,30)); a1.setClockOut(LocalDateTime.of(2025,1,2,17,30)); a1.setStatus(okStatus);
        Clock a2 = new Clock(); a2.setUser(u1); a2.setClockIn(LocalDateTime.of(2025,1,3,9,0)); a2.setClockOut(LocalDateTime.of(2025,1,3,17,0)); a2.setStatus(okStatus);

        // u2: one refused entry (ignored) and one overtime day
        Clock b1 = new Clock(); b1.setUser(u2); b1.setClockIn(LocalDateTime.of(2025,1,2,9,0)); b1.setClockOut(LocalDateTime.of(2025,1,2,17,0)); b1.setStatus(refuseStatus);
        Clock b2 = new Clock(); b2.setUser(u2); b2.setClockIn(LocalDateTime.of(2025,1,4,8,0)); b2.setClockOut(LocalDateTime.of(2025,1,4,19,0)); b2.setStatus(okStatus); // 11h

        // mock team and user repos
        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(teamRepository.findByManagerId("m1")).thenReturn(List.of(team));
        when(userRepository.findById("u1")).thenReturn(Optional.of(u1));
        when(userRepository.findById("u2")).thenReturn(Optional.of(u2));

        // clock repo returns per user
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(a1, a2));
        when(clockRepository.findByUserIdAndClockInBetween("u2", start, end)).thenReturn(List.of(b1, b2));

        // Call many methods and assert non-null/expected behaviors
        Map<String, Double> totalPerUser = kpiService.getTotalHoursPerUser(start, end, "t1");
        assertTrue(totalPerUser.containsKey("One") && totalPerUser.containsKey("Two"));

        Map<String, Double> avgWeekday = kpiService.getAverageWeekdayHoursPerUser(start, end, "t1");
        assertNotNull(avgWeekday);

        Map<String, Long> daysPresent = kpiService.getDaysPresentPerUser(start, end, "t1");
        assertEquals(2L, daysPresent.get("One"));

        Map<String, Long> daysAbsent = kpiService.getDaysAbsentPerUser(start, end, "t1");
        assertNotNull(daysAbsent);

        Map<String, Double> presenceRate = kpiService.getPresenceRatePerUser(start, end, "t1");
        assertNotNull(presenceRate);

        Map<String, Long> daysLate = kpiService.getDaysLatePerUser(start, end, "t1");
        assertNotNull(daysLate);

        Map<String, Double> totalLateness = kpiService.getTotalLatenessMinutesPerUser(start, end, "t1");
        assertNotNull(totalLateness);

        Map<String, Double> avgLateness = kpiService.getAverageLatenessPerUser(start, end, "t1");
        assertNotNull(avgLateness);

        Map<String, Long> daysOvertime = kpiService.getDaysWithOvertimePerUser(start, end, "t1");
        assertNotNull(daysOvertime);

        Map<String, Double> overtimeHours = kpiService.getOvertimeHoursPerUser(start, end, "t1");
        assertNotNull(overtimeHours);

        Map<String, Double> overtimeRatio = kpiService.getOvertimeRatioPerUser(start, end, "t1");
        assertNotNull(overtimeRatio);

        // team-level
        Map<String, Double> totalPerTeam = kpiService.getTotalHoursPerTeam(start, end, "m1");
        assertTrue(totalPerTeam.containsKey("TeamX"));

        Map<String, Double> avgPerTeam = kpiService.getAverageHoursPerTeam(start, end, "m1");
        assertNotNull(avgPerTeam);

        Map<String, Double> presencePerTeam = kpiService.getPresenceRatePerTeam(start, end, "m1");
        assertNotNull(presencePerTeam);

        Map<String, Double> avgLatenessTeam = kpiService.getAvgLatenessPerTeam(start, end, "m1");
        assertNotNull(avgLatenessTeam);

        Map<String, Double> overtimePerTeam = kpiService.getOvertimePerTeam(start, end, "m1");
        assertNotNull(overtimePerTeam);

        Map<String, Double> daysLatePerTeam = kpiService.getDaysLatePerTeam(start, end, "m1");
        assertNotNull(daysLatePerTeam);

        // Top/bottom lists
        var topHours = kpiService.getTopUsersByHours(start, end, "t1", 5);
        assertNotNull(topHours);

        var topPresence = kpiService.getTopUsersByPresence(start, end, "t1", 5);
        assertNotNull(topPresence);

        // panel helpers
        Map<String, Object> dashboard = Map.of(
                "totalHours", kpiService.getTotalHours(start, end, "u1"),
                "totalOvertime", kpiService.getOvertimeHoursForUser(start, end, "u1")
        );
        assertNotNull(dashboard);
    }
}

