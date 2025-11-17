package com.daphos.timetracking.controller;

import com.daphos.timetracking.dto.workingtime.WorkingTimeRequest;
import com.daphos.timetracking.dto.workingtime.WorkingTimeResponse;
import com.daphos.timetracking.service.WorkingTimeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/working-times")
public class WorkingTimeController {

    private final WorkingTimeService workingTimeService;

    public WorkingTimeController(WorkingTimeService workingTimeService) {
        this.workingTimeService = workingTimeService;
    }

    @PostMapping
    public ResponseEntity<WorkingTimeResponse> create(@RequestBody @Valid WorkingTimeRequest request) {
        WorkingTimeResponse created = workingTimeService.createWorkingTime(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkingTimeResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(workingTimeService.findById(id));
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<WorkingTimeResponse>> getByEmployee(@PathVariable Long employeeId) {
        return ResponseEntity.ok(workingTimeService.findAllWorkingTimesForEmployee(employeeId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkingTimeResponse> update(@PathVariable Long id, @RequestBody @Valid WorkingTimeRequest request) {
        WorkingTimeResponse updated = workingTimeService.updateWorkingTime(id, request);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        workingTimeService.deleteWorkingTime(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<WorkingTimeResponse>> getAllEmployees() {
        return ResponseEntity.ok(workingTimeService.findAllWorkingTimes());
    }
}
