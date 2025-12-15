package com.timemanager.backend.clock;

import com.timemanager.backend.status.Status;
import com.timemanager.backend.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ClockRepositoryTest {

    private ClockRepository clockRepository;

    private User user;
    private Clock clock;
    private Status status;

    @BeforeEach
    void setUp() {
        clockRepository = Mockito.mock(ClockRepository.class);

        user = new User();
        user.setId("u1");

        status = new Status();
        status.setName("Waiting");

        clock = new Clock();
        clock.setId("c1");
        clock.setUser(user);
        clock.setStatus(status);
        clock.setClockIn(LocalDateTime.now().minusHours(8));
        clock.setClockOut(LocalDateTime.now());
        clock.setClockDate("2025-10-24");
    }

    @Test
    void shouldFindByUserId() {
        when(clockRepository.findByUserId("u1")).thenReturn(List.of(clock));

        List<Clock> clocks = clockRepository.findByUserId("u1");

        assertThat(clocks).hasSize(1);
        assertThat(clocks.get(0).getUser()).isEqualTo(user);
        verify(clockRepository).findByUserId("u1");
    }

    @Test
    void shouldFindByUserAndClockOutIsNull() {
        when(clockRepository.findByUserAndClockOutIsNull(user)).thenReturn(Optional.of(clock));

        Optional<Clock> result = clockRepository.findByUserAndClockOutIsNull(user);

        assertThat(result).isPresent();
        assertThat(result.get().getUser()).isEqualTo(user);
        verify(clockRepository).findByUserAndClockOutIsNull(user);
    }

    @Test
    void shouldCheckExistsByUserAndClockDate() {
        when(clockRepository.existsByUserAndClockDate(user, "2025-10-24")).thenReturn(true);

        boolean exists = clockRepository.existsByUserAndClockDate(user, "2025-10-24");

        assertThat(exists).isTrue();
        verify(clockRepository).existsByUserAndClockDate(user, "2025-10-24");
    }

    @Test
    void shouldFindByUserIdAndClockInBetween() {
        LocalDateTime start = LocalDateTime.now().minusDays(1);
        LocalDateTime end = LocalDateTime.now();
        when(clockRepository.findByUserIdAndClockInBetween("u1", start, end)).thenReturn(List.of(clock));

        List<Clock> result = clockRepository.findByUserIdAndClockInBetween("u1", start, end);

        assertThat(result).hasSize(1);
        verify(clockRepository).findByUserIdAndClockInBetween("u1", start, end);
    }

    @Test
    void shouldFindByUserInAndStatus() {
        List<User> users = List.of(user);
        when(clockRepository.findByUserInAndStatus(users, status)).thenReturn(List.of(clock));

        List<Clock> result = clockRepository.findByUserInAndStatus(users, status);

        assertThat(result).hasSize(1);
        verify(clockRepository).findByUserInAndStatus(users, status);
    }
}
