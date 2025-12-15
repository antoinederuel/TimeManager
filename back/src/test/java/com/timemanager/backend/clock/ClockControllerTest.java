package com.timemanager.backend.clock;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.timemanager.backend.exception.RestExceptionHandler;
import com.timemanager.backend.user.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ClockControllerTest {

    @InjectMocks
    private ClockController clockController;

    @Mock
    private ClockService clockService;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        // Ensure @AuthenticationPrincipal is resolved during MockMvc tests
        AuthenticationPrincipalArgumentResolver resolver = new AuthenticationPrincipalArgumentResolver();

        // Configure ObjectMapper to handle Java 8 date/time (LocalDateTime)
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter(mapper);

        mockMvc = MockMvcBuilders.standaloneSetup(clockController)
                .setCustomArgumentResolvers(resolver)
                .setMessageConverters(converter)
                .setControllerAdvice(new RestExceptionHandler())
                .build();
    }

    @AfterEach
    void tearDown() {
        // Clear the security context after each test to avoid cross-test pollution
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldReturnPendingClocksForTeam() throws Exception {
        User manager = new User();
        manager.setId("managerId");

        doReturn(Collections.emptyList()).when(clockService).getPendingClocksForTeam(anyString());

        // Set the security context so the AuthenticationPrincipalArgumentResolver can resolve the principal
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(manager, null));

        mockMvc.perform(get("/api/clocks/manager/pending")
                        .principal(new TestingAuthenticationToken(manager, null)))
                .andExpect(status().isOk());

        verify(clockService).getPendingClocksForTeam(eq("managerId"));
    }

    @Test
    void shouldClockInUser() throws Exception {
        User user = new User();
        user.setId("userId");
        doReturn(new Clock()).when(clockService).clockIn(anyString());

        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(user, null));

        mockMvc.perform(post("/api/clocks/in")
                        .principal(new TestingAuthenticationToken(user, null)))
                .andExpect(status().isOk());

        verify(clockService).clockIn(eq("userId"));
    }

    @Test
    void shouldClockOutUser() throws Exception {
        User user = new User();
        user.setId("userId");
        doReturn(new Clock()).when(clockService).clockOut(anyString());

        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(user, null));

        mockMvc.perform(post("/api/clocks/out")
                        .principal(new TestingAuthenticationToken(user, null)))
                .andExpect(status().isOk());

        verify(clockService).clockOut(eq("userId"));
    }

    @Test
    void shouldSubmitManualClock() throws Exception {
        User user = new User();
        user.setId("userId");

        ClockRequestDTO dto = new ClockRequestDTO();
        dto.setClockIn(LocalDateTime.of(2025, 10, 24, 6, 0));
        dto.setClockOut(LocalDateTime.of(2025, 10, 24, 14, 0));
        dto.setJustification("Worked remotely");

        doReturn(new Clock()).when(clockService).submitManualClock(
                anyString(), any(), any(), anyString());

        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(user, null));

        mockMvc.perform(post("/api/clocks/manual")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clockIn\":\"2025-10-24T06:00:00\",\"clockOut\":\"2025-10-24T14:00:00\",\"justification\":\"Worked remotely\"}")
                        .principal(new TestingAuthenticationToken(user, null)))
                .andExpect(status().isOk());

        verify(clockService).submitManualClock(eq("userId"), any(LocalDateTime.class), any(LocalDateTime.class), eq("Worked remotely"));
    }

    @Test
    void shouldUpdateClockStatus() throws Exception {
        User manager = new User();
        manager.setId("managerId");

        doReturn(new Clock()).when(clockService).updateClockStatus(anyString(), anyString(), anyString());

        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(manager, null));

        mockMvc.perform(put("/api/clocks/anyId/status")
                        .param("statusName", "Validate")
                        .principal(new TestingAuthenticationToken(manager, null)))
                .andExpect(status().isOk());

        verify(clockService).updateClockStatus(eq("managerId"), eq("Validate"), eq("anyId"));
    }

    @Test
    void shouldReturnSummaryForUser() throws Exception {
        doReturn(Collections.emptyList()).when(clockService).getClocksForUser(anyString());
        mockMvc.perform(get("/api/clocks/users/u1/summary"))
                .andExpect(status().isOk());

        verify(clockService).getClocksForUser(eq("u1"));
    }

    @Test
    void manualClockValidationShouldReturnBadRequestWhenDtoInvalid() throws Exception {
        // missing justification -> validation should fail
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(new User(), null));
        mockMvc.perform(post("/api/clocks/manual")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clockIn\":\"2025-10-24T06:00:00\",\"clockOut\":\"2025-10-24T14:00:00\"}")
                        )
                .andExpect(status().isBadRequest());
    }

    @Test
    void endpointsShouldRejectWhenPrincipalMissing() throws Exception {
        // No principal set -> controller should throw IllegalArgumentException in some endpoints
        mockMvc.perform(post("/api/clocks/in")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/clocks/out")).andExpect(status().isUnauthorized());
        mockMvc.perform(put("/api/clocks/anyId/status").param("statusName", "Validate")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/clocks/manager/pending")).andExpect(status().isUnauthorized());
    }
}
