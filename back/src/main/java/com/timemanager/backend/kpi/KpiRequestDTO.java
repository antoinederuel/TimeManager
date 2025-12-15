package com.timemanager.backend.kpi;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class KpiRequestDTO {
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String teamId;
    private String UserId;
    private String role;
}
