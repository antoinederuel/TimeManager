package com.timemanager.backend.clock;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.timemanager.backend.user.User;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClockControllerUnitTest {

    private ClockService clockService;
    private ClockController controller;

    @BeforeEach
    void setUp() {
        clockService = mock(ClockService.class);
        controller = new ClockController(clockService);
    }

    @Test
    void clockInShouldThrowWhenPrincipalMissing() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> controller.clockIn(null));
        assertTrue(ex.getMessage().contains("User must be authenticated"));
    }

    @Test
    void clockOutShouldThrowWhenPrincipalMissing() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> controller.clockOut(null));
        assertTrue(ex.getMessage().contains("User must be authenticated"));
    }

    @Test
    void submitManualClockShouldThrowWhenPrincipalMissing() {
        ClockRequestDTO dto = new ClockRequestDTO();
        dto.setClockIn(LocalDateTime.now());
        dto.setClockOut(LocalDateTime.now().plusHours(8));
        dto.setJustification("Justif");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> controller.submitManualClock(dto, null));
        assertTrue(ex.getMessage().contains("User must be authenticated"));
    }

    @Test
    void updateStatusShouldThrowWhenManagerMissing() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> controller.updateStatus("c1", "Validate", null));
        assertTrue(ex.getMessage().contains("User must be authenticated"));
    }

    @Test
    void getPendingClocksShouldThrowWhenManagerMissing() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> controller.getPendingClocksForTeam(null));
        assertTrue(ex.getMessage().contains("User must be authenticated"));
    }

    @Test
    void clockInDelegatesToService() {
        User user = new User(); user.setId("u1");
        Clock c = new Clock(); c.setId("c1");
        when(clockService.clockIn("u1")).thenReturn(c);

        var resp = controller.clockIn(user);
        assertEquals("c1", resp.getBody().getId());
        verify(clockService).clockIn("u1");
    }

    @Test
    void clockOutDelegatesToService() {
        User user = new User(); user.setId("u1");
        Clock c = new Clock(); c.setId("c2");
        when(clockService.clockOut("u1")).thenReturn(c);

        var resp = controller.clockOut(user);
        assertEquals("c2", resp.getBody().getId());
        verify(clockService).clockOut("u1");
    }

    @Test
    void submitManualDelegatesToService() {
        User user = new User(); user.setId("u1");
        ClockRequestDTO dto = new ClockRequestDTO();
        dto.setClockIn(LocalDateTime.now());
        dto.setClockOut(LocalDateTime.now().plusHours(8));
        dto.setJustification("Justif");
        Clock c = new Clock(); c.setId("cm1");
        when(clockService.submitManualClock(eq("u1"), any(), any(), eq("Justif"))).thenReturn(c);

        var resp = controller.submitManualClock(dto, user);
        assertEquals("cm1", resp.getBody().getId());
        verify(clockService).submitManualClock(eq("u1"), any(), any(), eq("Justif"));
    }

    @Test
    void getClocksForUserDelegates() {
        List<Clock> list = List.of(new Clock());
        when(clockService.getClocksForUser("u1")).thenReturn(list);
        var resp = controller.getClocksForUser("u1");
        assertEquals(list, resp.getBody());
    }
}

