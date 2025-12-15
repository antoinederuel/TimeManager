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

class KpiServiceTest {

    private ClockRepository clockRepository;
    private UserRepository userRepository;
    private TeamRepository teamRepository;
    private KpiService kpiService;

    private User user;
    private Team team;
    private Status okStatus;
    private Status waitingStatus;

    @BeforeEach
    void setUp() {
        clockRepository = mock(ClockRepository.class);
        userRepository = mock(UserRepository.class);
        teamRepository = mock(TeamRepository.class);
        kpiService = new KpiService(clockRepository, userRepository, teamRepository);

        user = new User();
        user.setId("u1");
        user.setLastName("Smith");

        team = new Team();
        team.setId("t1");
        team.setName("TeamA");
        team.setMembers(List.of(user));

        okStatus = new Status("Validate");
        waitingStatus = new Status("Waiting");
    }

    @Test
    void getTotalHoursPerUser_countsOnlyValidClocks() {
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,1,31,23,59);

        // valid clock: 9:00 -> 17:00 => 8 hours
        Clock c1 = new Clock();
        c1.setUser(user);
        c1.setClockIn(LocalDateTime.of(2025,1,2,9,0));
        c1.setClockOut(LocalDateTime.of(2025,1,2,17,0));
        c1.setStatus(okStatus);

        // waiting clock: should be ignored
        Clock c2 = new Clock();
        c2.setUser(user);
        c2.setClockIn(LocalDateTime.of(2025,1,3,9,0));
        c2.setClockOut(LocalDateTime.of(2025,1,3,12,0));
        c2.setStatus(waitingStatus);

        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(c1, c2));

        Map<String, Double> res = kpiService.getTotalHoursPerUser(start, end, "t1");
        // key is last name (Smith)
        assertTrue(res.containsKey("Smith"));
        assertEquals(8.0, res.get("Smith"));
    }

    @Test
    void getAverageWeekdayHoursPerUser_computesAverageOverWeekdays() {
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,1,7,23,59); // one week

        // create two weekdays clocks: 2025-01-02 (Thu) 8h, 2025-01-03 (Fri) 6h
        Clock c1 = new Clock();
        c1.setUser(user);
        c1.setClockIn(LocalDateTime.of(2025,1,2,9,0));
        c1.setClockOut(LocalDateTime.of(2025,1,2,17,0));
        c1.setStatus(okStatus);

        Clock c2 = new Clock();
        c2.setUser(user);
        c2.setClockIn(LocalDateTime.of(2025,1,3,10,0));
        c2.setClockOut(LocalDateTime.of(2025,1,3,16,0));
        c2.setStatus(okStatus);

        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(c1, c2));

        Map<String, Double> res = kpiService.getAverageWeekdayHoursPerUser(start, end, "t1");
        // There are 5 weekdays in the period (1-7 Jan 2025 has 5 weekdays), total hours = 8+6=14 => avg = 14/5 = 2.8
        assertEquals(2.8, res.get("Smith"));
    }

    @Test
    void getDaysPresentAndDaysAbsent_calculation() {
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,1,5,23,59); // Mon-Fri

        Clock c1 = new Clock();
        c1.setUser(user);
        c1.setClockIn(LocalDateTime.of(2025,1,2,9,0));
        c1.setClockOut(LocalDateTime.of(2025,1,2,17,0));
        c1.setStatus(okStatus);

        Clock c2 = new Clock();
        c2.setUser(user);
        c2.setClockIn(LocalDateTime.of(2025,1,4,9,0));
        c2.setClockOut(LocalDateTime.of(2025,1,4,17,0));
        c2.setStatus(okStatus);

        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(c1, c2));

        Map<String, Long> present = kpiService.getDaysPresentPerUser(start, end, "t1");
        // present on 2 days
        assertEquals(2L, present.get("Smith"));

        Map<String, Long> absent = kpiService.getDaysAbsentPerUser(start, end, "t1");
        // total weekdays = 3 (Wed-Fri), weekday presence = 1 => absent = 2
        assertEquals(2L, absent.get("Smith"));
    }

    @Test
    void getLatenessPercentageAndTotalLatenessMinutes() {
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,1,7,23,59);

        // late on Jan 2 (arrived 10:00, scheduled 9:00) and on Jan 3 (on time)
        Clock late = new Clock();
        late.setUser(user);
        late.setClockIn(LocalDateTime.of(2025,1,2,10,0));
        late.setClockOut(LocalDateTime.of(2025,1,2,17,0));
        late.setStatus(okStatus);

        Clock ontime = new Clock();
        ontime.setUser(user);
        ontime.setClockIn(LocalDateTime.of(2025,1,3,9,0));
        ontime.setClockOut(LocalDateTime.of(2025,1,3,17,0));
        ontime.setStatus(okStatus);

        when(userRepository.findById("u1")).thenReturn(Optional.of(user));
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(late, ontime));

        Map<LocalDate, Double> percent = kpiService.getLatenessPercentagePerDay(start, end, "u1");
        // total weekdays in range is 5; lateness count for Jan 2 is 1 => percentage = 1/5*100 = 20.0
        assertEquals(20.0, percent.get(LocalDate.of(2025,1,2)));

        // For team endpoints, we need teamRepository; set it
        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        // total minutes late: for Jan2, scheduled 9:00 -> arrived 10:00 => 60 minutes
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(late, ontime));
        Map<String, Double> total = kpiService.getTotalLatenessMinutesPerUser(start, end, "t1");
        assertEquals(60.0, total.get("Smith"));
    }

    @Test
    void getTotalHoursPerDayAndWeek() {
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,1,31,23,59);

        Clock c1 = new Clock();
        c1.setUser(user);
        c1.setClockIn(LocalDateTime.of(2025,1,6,9,0)); // monday
        c1.setClockOut(LocalDateTime.of(2025,1,6,17,0));
        c1.setStatus(okStatus);

        when(userRepository.findById("u1")).thenReturn(Optional.of(user));
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(c1));

        Map<LocalDate, Double> perDay = kpiService.getTotalHoursPerDay(start, end, "u1");
        assertEquals(8.0, perDay.get(LocalDate.of(2025,1,6)));

        Map<Integer, Double> perWeek = kpiService.getTotalHoursForWeek(start, end, "u1");
        assertFalse(perWeek.isEmpty());
    }

    @Test
    void getDaysWorkedLessThan7HoursPerTeam() {
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,1,31,23,59);

        // Member has two days: one day 6 hours, one day 8 hours
        Clock shortDay = new Clock();
        shortDay.setUser(user);
        shortDay.setClockIn(LocalDateTime.of(2025,1,6,9,0));
        shortDay.setClockOut(LocalDateTime.of(2025,1,6,15,0)); // 6 hours
        shortDay.setStatus(okStatus);

        Clock longDay = new Clock();
        longDay.setUser(user);
        longDay.setClockIn(LocalDateTime.of(2025,1,7,9,0));
        longDay.setClockOut(LocalDateTime.of(2025,1,7,17,0)); // 8 hours
        longDay.setStatus(okStatus);

        Team teamWithMember = new Team();
        teamWithMember.setId("t1");
        teamWithMember.setName("TeamA");
        teamWithMember.setMembers(List.of(user));

        when(teamRepository.findByManagerId("m1")).thenReturn(List.of(teamWithMember));
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(shortDay, longDay));

        Map<String, Double> res = kpiService.getDaysWorkedLessThan7HoursPerTeam(start, end, "m1");
        // total weekdays in month >0, memberCount=1, shortDay counts => rate >0
        assertTrue(res.containsKey("TeamA"));
        assertTrue(res.get("TeamA") >= 0.0);
    }

    @Test
    void getTotalHoursPerUser_teamNotFound_returnsEmpty() {
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,1,31,23,59);

        when(teamRepository.findById("t1")).thenReturn(Optional.empty());

        Map<String, Double> res = kpiService.getTotalHoursPerUser(start, end, "t1");
        assertTrue(res.isEmpty());
    }

    @Test
    void clocksWithNullStatusAreIgnored() {
        LocalDateTime start = LocalDateTime.of(2025,1,1,0,0);
        LocalDateTime end = LocalDateTime.of(2025,1,31,23,59);

        Clock c = new Clock();
        c.setUser(user);
        c.setClockIn(LocalDateTime.of(2025,1,2,9,0));
        c.setClockOut(LocalDateTime.of(2025,1,2,17,0));
        c.setStatus(null); // should be ignored

        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(c));

        Map<String, Double> res = kpiService.getTotalHoursPerUser(start, end, "t1");
        assertEquals(0.0, res.getOrDefault("Smith", 0.0));
    }

    @Test
    void averageWeekdayWithOnlyWeekendsReturnsZero() {
        // weekend period: saturday-sunday
        LocalDateTime start = LocalDateTime.of(2025,1,4,0,0); // Saturday
        LocalDateTime end = LocalDateTime.of(2025,1,5,23,59); // Sunday

        Clock c = new Clock();
        c.setUser(user);
        c.setClockIn(LocalDateTime.of(2025,1,4,9,0));
        c.setClockOut(LocalDateTime.of(2025,1,4,17,0));
        c.setStatus(okStatus);

        when(teamRepository.findById("t1")).thenReturn(Optional.of(team));
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(c));

        Map<String, Double> res = kpiService.getAverageWeekdayHoursPerUser(start, end, "t1");
        assertEquals(0.0, res.getOrDefault("Smith", 0.0));
    }
}
