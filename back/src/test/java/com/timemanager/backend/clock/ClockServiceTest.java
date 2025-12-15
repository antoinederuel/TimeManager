package com.timemanager.backend.clock;

import com.timemanager.backend.status.Status;
import com.timemanager.backend.status.StatusRepository;
import com.timemanager.backend.team.TeamService;
import com.timemanager.backend.user.User;
import com.timemanager.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClockServiceTest {

    @Mock
    private ClockRepository clockRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StatusRepository statusRepository;

    @Mock
    private TeamService teamService;

    @Mock
    private MongoTemplate mongoTemplate;

    private ClockService clockService;

    @BeforeEach
    void setUp() {
        clockService = new ClockService(clockRepository, userRepository, statusRepository, teamService, mongoTemplate);
    }

    @Test
    void findUserShouldReturnWhenPresent() {
        User user = new User();
        user.setId("u1");
        when(userRepository.findById("u1")).thenReturn(Optional.of(user));
        assertSame(user, clockService.findUser("u1"));
    }

    @Test
    void findUserShouldThrowWhenMissing() {
        when(userRepository.findById("x")).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> clockService.findUser("x"));
        assertTrue(ex.getMessage().contains("User not found"));
    }

    @Test
    void findStatusByNameShouldReturnWhenPresent() {
        Status s = new Status();
        s.setName("Waiting");
        when(statusRepository.findByName("Waiting")).thenReturn(Optional.of(s));
        assertSame(s, clockService.findStatusByName("Waiting"));
    }

    @Test
    void findStatusByNameShouldThrowWhenMissing() {
        when(statusRepository.findByName("nope")).thenReturn(Optional.empty());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> clockService.findStatusByName("nope"));
        assertTrue(ex.getMessage().contains("Status not found"));
    }

    @Test
    void handleClockClosesOpenClock() {
        User u = new User(); u.setId("u");
        Clock open = new Clock(); open.setUser(u); open.setClockOut(null);
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.findByUserAndClockOutIsNull(u)).thenReturn(Optional.of(open));
        when(clockRepository.save(any(Clock.class))).thenAnswer(inv -> inv.getArgument(0));

        Clock result = clockService.handleClock("u");

        assertNotNull(result.getClockOut());
        verify(clockRepository).save(open);
    }

    @Test
    void handleClockThrowsIfAlreadyExistsToday() {
        User u = new User(); u.setId("u");
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.findByUserAndClockOutIsNull(u)).thenReturn(Optional.empty());
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        when(clockRepository.existsByUserAndClockDate(u, today)).thenReturn(true);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> clockService.handleClock("u"));
        assertTrue(ex.getMessage().contains("déjà été effectué"));
    }

    @Test
    void handleClockCreatesNewWhenNoOpenAndNoExisting() {
        User u = new User(); u.setId("u");
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.findByUserAndClockOutIsNull(u)).thenReturn(Optional.empty());
        when(clockRepository.existsByUserAndClockDate(eq(u), anyString())).thenReturn(false);
        when(clockRepository.save(any(Clock.class))).thenAnswer(inv -> inv.getArgument(0));

        Clock created = clockService.handleClock("u");

        assertNotNull(created.getClockIn());
        assertEquals(u, created.getUser());
        verify(clockRepository).save(created);
    }

    @Test
    void clockInThrowsWhenOpenExists() {
        User u = new User(); u.setId("u");
        Clock open = new Clock(); open.setUser(u);
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.findByUserAndClockOutIsNull(u)).thenReturn(Optional.of(open));

        assertThrows(IllegalStateException.class, () -> clockService.clockIn("u"));
    }

    @Test
    void clockInThrowsWhenExistsToday() {
        User u = new User(); u.setId("u");
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.findByUserAndClockOutIsNull(u)).thenReturn(Optional.empty());
        String today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
        when(clockRepository.existsByUserAndClockDate(u, today)).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> clockService.clockIn("u"));
    }

    @Test
    void clockInCreatesNew() {
        User u = new User(); u.setId("u");
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.findByUserAndClockOutIsNull(u)).thenReturn(Optional.empty());
        when(clockRepository.existsByUserAndClockDate(eq(u), anyString())).thenReturn(false);
        when(clockRepository.save(any(Clock.class))).thenAnswer(inv -> inv.getArgument(0));

        Clock saved = clockService.clockIn("u");
        assertNotNull(saved.getClockIn());
        assertEquals(u, saved.getUser());
    }

    @Test
    void clockOutThrowsWhenNoOpen() {
        User u = new User(); u.setId("u");
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.findByUserAndClockOutIsNull(u)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> clockService.clockOut("u"));
    }

    @Test
    void clockOutThrowsWhenManualEntry() {
        User u = new User(); u.setId("u");
        Clock open = new Clock(); open.setUser(u); open.setStatus(new Status());
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.findByUserAndClockOutIsNull(u)).thenReturn(Optional.of(open));

        assertThrows(IllegalStateException.class, () -> clockService.clockOut("u"));
    }

    @Test
    void clockOutClosesOpen() {
        User u = new User(); u.setId("u");
        Clock open = new Clock(); open.setUser(u); open.setStatus(null);
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.findByUserAndClockOutIsNull(u)).thenReturn(Optional.of(open));
        when(clockRepository.save(any(Clock.class))).thenAnswer(inv -> inv.getArgument(0));

        Clock closed = clockService.clockOut("u");
        assertNotNull(closed.getClockOut());
        verify(clockRepository).save(open);
    }

    @Test
    void getClocksForUserThrowsWhenUserMissing() {
        when(userRepository.existsById("u")).thenReturn(false);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> clockService.getClocksForUser("u"));
        assertTrue(ex.getMessage().contains("User not found"));
    }

    @Test
    void getClocksForUserReturnsList() {
        when(userRepository.existsById("u")).thenReturn(true);
        Clock c = new Clock();
        when(clockRepository.findByUserId("u")).thenReturn(List.of(c));
        List<Clock> list = clockService.getClocksForUser("u");
        assertEquals(1, list.size());
    }

    @Test
    void submitManualClockThrowsWhenAlreadyExists() {
        User u = new User(); u.setId("u");
        LocalDateTime in = LocalDateTime.of(2025, 10, 24, 8, 0);
        LocalDateTime out = LocalDateTime.of(2025, 10, 24, 17, 0);
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.existsByUserAndClockDate(eq(u), anyString())).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> clockService.submitManualClock("u", in, out, "x"));
    }

    @Test
    void submitManualClockThrowsWhenClockOutNull() {
        User u = new User(); u.setId("u");
        LocalDateTime in = LocalDateTime.of(2025, 10, 24, 8, 0);
        when(userRepository.findById("u")).thenReturn(Optional.of(u));

        assertThrows(IllegalStateException.class, () -> clockService.submitManualClock("u", in, null, "x"));
    }

    @Test
    void submitManualClockThrowsWhenInAfterOut() {
        User u = new User(); u.setId("u");
        LocalDateTime in = LocalDateTime.of(2025, 10, 24, 18, 0);
        LocalDateTime out = LocalDateTime.of(2025, 10, 24, 17, 0);
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.existsByUserAndClockDate(eq(u), anyString())).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> clockService.submitManualClock("u", in, out, "x"));
    }

    @Test
    void submitManualClockCreatesWaitingEntry() {
        User u = new User(); u.setId("u");
        LocalDateTime in = LocalDateTime.of(2025, 10, 24, 8, 0);
        LocalDateTime out = LocalDateTime.of(2025, 10, 24, 17, 0);
        Status waiting = new Status(); waiting.setName("Waiting");
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.existsByUserAndClockDate(eq(u), anyString())).thenReturn(false);
        when(statusRepository.findByName("Waiting")).thenReturn(Optional.of(waiting));
        when(clockRepository.save(any(Clock.class))).thenAnswer(inv -> inv.getArgument(0));

        Clock saved = clockService.submitManualClock("u", in, out, "justif");
        assertEquals("justif", saved.getCommentaire());
        assertEquals(waiting, saved.getStatus());
        assertEquals(u, saved.getUser());
    }

    @Test
    void submitManualClockThrowsWhenUserMissing() {
        when(userRepository.findById("nope")).thenReturn(Optional.empty());
        LocalDateTime in = LocalDateTime.of(2025, 10, 24, 8, 0);
        LocalDateTime out = LocalDateTime.of(2025, 10, 24, 17, 0);
        assertThrows(RuntimeException.class, () -> clockService.submitManualClock("nope", in, out, "x"));
    }

    @Test
    void submitManualClockThrowsWhenClockInNull() {
        User u = new User(); u.setId("u");
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        LocalDateTime out = LocalDateTime.of(2025, 10, 24, 17, 0);
        assertThrows(IllegalStateException.class, () -> clockService.submitManualClock("u", null , out, "x"));
    }

    @Test
    void clockOutThrowsWhenUserMissing() {
        when(userRepository.findById("nope")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> clockService.clockOut("nope"));
    }

    @Test
    void updateClockStatusThrowsWhenClockNotFound() {
        when(clockRepository.findById("c1")).thenReturn(Optional.empty());
        assertThrows(IllegalStateException.class, () -> clockService.updateClockStatus("m", "Validate", "c1"));
    }

    @Test
    void updateClockStatusThrowsWhenNotWaiting() {
        Clock c = new Clock();
        Status s = new Status(); s.setName("Validate");
        c.setStatus(s);
        when(clockRepository.findById("c1")).thenReturn(Optional.of(c));

        assertThrows(IllegalStateException.class, () -> clockService.updateClockStatus("m", "Validate", "c1"));
    }

    @Test
    void updateClockStatusThrowsWhenInvalidStatusName() {
        Clock c = new Clock();
        Status waiting = new Status(); waiting.setName("Waiting");
        c.setStatus(waiting);
        when(clockRepository.findById("c1")).thenReturn(Optional.of(c));

        assertThrows(IllegalArgumentException.class, () -> clockService.updateClockStatus("m", "Bad", "c1"));
    }

    @Test
    void updateClockStatusSucceedsForValidate() {
        Clock c = new Clock();
        Status waiting = new Status(); waiting.setName("Waiting");
        c.setStatus(waiting);
        when(clockRepository.findById("c1")).thenReturn(Optional.of(c));
        Status validate = new Status(); validate.setName("Validate");
        when(statusRepository.findByName("Validate")).thenReturn(Optional.of(validate));
        User manager = new User(); manager.setId("m");
        when(userRepository.findById("m")).thenReturn(Optional.of(manager));
        when(clockRepository.save(any(Clock.class))).thenAnswer(inv -> inv.getArgument(0));

        Clock updated = clockService.updateClockStatus("m","Validate","c1");
        assertEquals(validate, updated.getStatus());
        assertEquals(manager, updated.getValidateBy());
    }

    @Test
    void updateClockStatusSucceedsForRefuse() {
        Clock c = new Clock();
        Status waiting = new Status(); waiting.setName("Waiting");
        c.setStatus(waiting);
        when(clockRepository.findById("c2")).thenReturn(Optional.of(c));
        Status refuse = new Status(); refuse.setName("Refuse");
        when(statusRepository.findByName("Refuse")).thenReturn(Optional.of(refuse));
        User manager = new User(); manager.setId("m2");
        when(userRepository.findById("m2")).thenReturn(Optional.of(manager));
        when(clockRepository.save(any(Clock.class))).thenAnswer(inv -> inv.getArgument(0));

        Clock updated = clockService.updateClockStatus("m2", "Refuse", "c2");
        assertEquals(refuse, updated.getStatus());
        assertEquals(manager, updated.getValidateBy());
    }

    @Test
    void updateClockStatusThrowsWhenManagerMissing() {
        Clock c = new Clock();
        Status waiting = new Status(); waiting.setName("Waiting");
        c.setStatus(waiting);
        when(clockRepository.findById("c3")).thenReturn(Optional.of(c));
        when(statusRepository.findByName("Validate")).thenReturn(Optional.of(new Status()));
        when(userRepository.findById("no_manager")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> clockService.updateClockStatus("no_manager", "Validate", "c3"));
    }

    @Test
    void getPendingClocksForTeamReturnsEmptyWhenNoMembers() {
        when(statusRepository.findByName("Waiting")).thenReturn(Optional.of(new Status()));
        when(teamService.getTeamMembersByManagerId("m")).thenReturn(List.of());
        List<Clock> res = clockService.getPendingClocksForTeam("m");
        assertTrue(res.isEmpty());
    }

    @Test
    void getPendingClocksForTeamReturnsList() {
        Status waiting = new Status(); waiting.setName("Waiting");
        User a = new User(); User b = new User();
        when(statusRepository.findByName("Waiting")).thenReturn(Optional.of(waiting));
        when(teamService.getTeamMembersByManagerId("m")).thenReturn(List.of(a, b));
        when(clockRepository.findByUserInAndStatus(List.of(a, b), waiting)).thenReturn(List.of(new Clock()));
        List<Clock> res = clockService.getPendingClocksForTeam("m");
        assertEquals(1, res.size());
    }

    @Test
    void getPendingClocksForTeamThrowsWhenStatusMissing() {
        when(statusRepository.findByName("Waiting")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> clockService.getPendingClocksForTeam("m"));
    }

    @Test
    void submitManualClockThrowsWhenStatusMissing() {
        User u = new User(); u.setId("u");
        LocalDateTime in = LocalDateTime.of(2025, 10, 24, 8, 0);
        LocalDateTime out = LocalDateTime.of(2025, 10, 24, 17, 0);
        when(userRepository.findById("u")).thenReturn(Optional.of(u));
        when(clockRepository.existsByUserAndClockDate(eq(u), anyString())).thenReturn(false);
        when(statusRepository.findByName("Waiting")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> clockService.submitManualClock("u", in, out, "x"));
    }

    @Test
    void updateClockStatusThrowsWhenStatusMissing() {
        Clock c = new Clock();
        Status waiting = new Status(); waiting.setName("Waiting");
        c.setStatus(waiting);
        when(clockRepository.findById("c4")).thenReturn(Optional.of(c));
        when(statusRepository.findByName("Validate")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> clockService.updateClockStatus("m", "Validate", "c4"));
    }

    @Test
    void updateClockStatusThrowsWhenStatusNull() {
        Clock c = new Clock();
        c.setStatus(null);
        when(clockRepository.findById("c5")).thenReturn(Optional.of(c));

        assertThrows(IllegalStateException.class, () -> clockService.updateClockStatus("m", "Validate", "c5"));
    }
}
