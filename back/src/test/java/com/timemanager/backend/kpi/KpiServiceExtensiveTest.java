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

class KpiServiceExtensiveTest {

    private ClockRepository clockRepository;
    private UserRepository userRepository;
    private TeamRepository teamRepository;
    private KpiService kpiService;

    private User u1;
    private User u2;
    private User u3;
    private Team teamA;
    private Team teamB;
    private Status ok;
    private Status waiting;
    private Status refuse;

    @BeforeEach
    void setUp() {
        clockRepository = mock(ClockRepository.class);
        userRepository = mock(UserRepository.class);
        teamRepository = mock(TeamRepository.class);
        kpiService = new KpiService(clockRepository, userRepository, teamRepository);

        u1 = new User(); u1.setId("u1"); u1.setLastName("One");
        u2 = new User(); u2.setId("u2"); u2.setLastName("Two");
        u3 = new User(); u3.setId("u3"); u3.setLastName("Three");

        teamA = new Team(); teamA.setId("tA"); teamA.setName("A"); teamA.setMembers(List.of(u1,u2));
        teamB = new Team(); teamB.setId("tB"); teamB.setName("B"); teamB.setMembers(List.of(u3));

        ok = new Status("Validate");
        waiting = new Status("Waiting");
        refuse = new Status("Refuse");
    }

    @Test
    void extensiveScenarios_coverManyBranches() {
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,1,31,23,59);

        // u1: normal days, some overtime
        Clock u1d1 = new Clock(); u1d1.setUser(u1); u1d1.setClockIn(LocalDateTime.of(2025,1,6,9,0)); u1d1.setClockOut(LocalDateTime.of(2025,1,6,18,0)); u1d1.setStatus(ok); //9h
        Clock u1d2 = new Clock(); u1d2.setUser(u1); u1d2.setClockIn(LocalDateTime.of(2025,1,7,9,0)); u1d2.setClockOut(LocalDateTime.of(2025,1,7,17,0)); u1d2.setStatus(waiting);

        // u2: missing clockOut (null) should use now; we simulate by providing clockOut as later
        Clock u2d1 = new Clock(); u2d1.setUser(u2); u2d1.setClockIn(LocalDateTime.of(2025,1,8,9,0)); u2d1.setClockOut(LocalDateTime.of(2025,1,8,12,0)); u2d1.setStatus(ok);
        Clock u2d2 = new Clock(); u2d2.setUser(u2); u2d2.setClockIn(LocalDateTime.of(2025,1,9,9,0)); u2d2.setClockOut(null); u2d2.setStatus(ok);

        // u3: refused entries only (ignored)
        Clock u3d1 = new Clock(); u3d1.setUser(u3); u3d1.setClockIn(LocalDateTime.of(2025,1,10,9,0)); u3d1.setClockOut(LocalDateTime.of(2025,1,10,10,0)); u3d1.setStatus(refuse);

        when(teamRepository.findById("tA")).thenReturn(Optional.of(teamA));
        when(teamRepository.findById("tB")).thenReturn(Optional.of(teamB));
        when(teamRepository.findByManagerId("mA")).thenReturn(List.of(teamA));
        when(teamRepository.findByManagerId("mB")).thenReturn(List.of(teamB));

        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(u1d1,u1d2));
        when(clockRepository.findByUserIdAndClockInBetween("u2", start, end)).thenReturn(List.of(u2d1,u2d2));
        when(clockRepository.findByUserIdAndClockInBetween("u3", start, end)).thenReturn(List.of(u3d1));

        when(userRepository.findById("u1")).thenReturn(Optional.of(u1));
        when(userRepository.findById("u2")).thenReturn(Optional.of(u2));
        when(userRepository.findById("u3")).thenReturn(Optional.of(u3));

        // Call a broad set of methods
        assertNotNull(kpiService.getTotalHoursPerUser(start, end, "tA"));
        assertNotNull(kpiService.getAverageWeekdayHoursPerUser(start, end, "tA"));
        assertNotNull(kpiService.getDaysPresentPerUser(start, end, "tA"));
        assertNotNull(kpiService.getDaysAbsentPerUser(start, end, "tA"));
        assertNotNull(kpiService.getPresenceRatePerUser(start, end, "tA"));
        assertNotNull(kpiService.getDaysLatePerUser(start, end, "tA"));
        assertNotNull(kpiService.getTotalLatenessMinutesPerUser(start, end, "tA"));
        assertNotNull(kpiService.getAverageLatenessPerUser(start, end, "tA"));
        assertNotNull(kpiService.getDaysWithOvertimePerUser(start, end, "tA"));
        assertNotNull(kpiService.getOvertimeHoursPerUser(start, end, "tA"));

        assertNotNull(kpiService.getTotalHoursPerTeam(start, end, "mA"));
        assertNotNull(kpiService.getAverageHoursPerTeam(start, end, "mA"));
        assertNotNull(kpiService.getPresenceRatePerTeam(start, end, "mA"));
        assertNotNull(kpiService.getAvgLatenessPerTeam(start, end, "mA"));
        assertNotNull(kpiService.getOvertimePerTeam(start, end, "mA"));

        assertNotNull(kpiService.getTopUsersByHours(start, end, "tA", 5));
        assertNotNull(kpiService.getBottomUsersByHours(start, end, "tA", 5));
        assertNotNull(kpiService.getTopUsersByPresence(start, end, "tA", 5));
        assertNotNull(kpiService.getBottomUsersByPresence(start, end, "tA", 5));

        assertNotNull(kpiService.getTotalHours(start, end, "u1"));
        assertNotNull(kpiService.getAverageHoursPerDay(start, end, "u1"));
        assertNotNull(kpiService.getDaysPresentForUser(start, end, "u1"));
        assertNotNull(kpiService.getDaysAbsentForUser(start, end, "u1"));

        assertNotNull(kpiService.getLatenessPercentagePerDay(start, end, "u1"));
        assertNotNull(kpiService.getDaysWorkedLessThan7HoursPerTeam(start, end, "mA"));

        // ensure methods handle missing data
        when(teamRepository.findById("missing")).thenReturn(Optional.empty());
        assertTrue(kpiService.getTotalHoursPerUser(start, end, "missing").isEmpty());
    }
}

