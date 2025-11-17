package com.daphos.timetracking.dto.workingtime;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WorkingTimeResponse {
    private Long id;
    private Long employeeId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
