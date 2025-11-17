package com.daphos.timetracking.dto.workingtime;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WorkingTimeRequest {

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    @NotNull(message = "Employee ID is required")
    private LocalDateTime startTime;

    @NotNull(message = "Employee ID is required")
    private LocalDateTime endTime;
}
