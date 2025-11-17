package com.daphos.timetracking.service;

import com.daphos.timetracking.dto.workingtime.WorkingTimeRequest;
import com.daphos.timetracking.dto.workingtime.WorkingTimeResponse;
import com.daphos.timetracking.entity.Employee;
import com.daphos.timetracking.entity.WorkingTime;
import com.daphos.timetracking.repository.WorkingTimeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing working time CRUD operations and converting between entity and DTO
 */

@Service
public class WorkingTimeService {

    private final WorkingTimeRepository workingTimeRepository;
    private final EmployeeService employeeService;

    public WorkingTimeService(WorkingTimeRepository workingTimeRepository, EmployeeService employeeService) {
        this.workingTimeRepository = workingTimeRepository;
        this.employeeService = employeeService;
    }

    public WorkingTimeResponse createWorkingTime(WorkingTimeRequest request) {
        if (workingTimeOverlaps(request)) {
            throw new RuntimeException("A working time overlap has been detected");
        }

        Employee employee = employeeService.findEntityById(request.getEmployeeId());
        WorkingTime workingTime = new WorkingTime();
        workingTime.setEmployee(employee);
        workingTime.setStartTime(request.getStartTime());
        workingTime.setEndTime(request.getEndTime());
        workingTimeRepository.save(workingTime);

        return toResponse(workingTime);
    }

    public WorkingTimeResponse updateWorkingTime(Long id, WorkingTimeRequest request) {
        if (workingTimeOverlaps(request)) {
            throw new RuntimeException("A working time overlap has been detected");
        }

        WorkingTime workingTime = findEntityById(id);
        Employee employee = employeeService.findEntityById(request.getEmployeeId());
        workingTime.setEmployee(employee);
        workingTime.setStartTime(request.getStartTime());
        workingTime.setEndTime(request.getEndTime());
        workingTimeRepository.save(workingTime);

        return toResponse(workingTime);
    }

    public void deleteWorkingTime(Long id) {
        workingTimeRepository.deleteById(id);
    }

    public WorkingTimeResponse findById(Long id) {
        return toResponse(workingTimeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("WorkingTime not found")));
    }

    public WorkingTime findEntityById(Long id) {
        return workingTimeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("WorkingTime not found"));
    }

    public List<WorkingTimeResponse> findAllWorkingTimesForEmployee(Long employeeId) {
        return workingTimeRepository.findByEmployeeId(employeeId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<WorkingTimeResponse> findAllWorkingTimes() {
        return workingTimeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private WorkingTimeResponse toResponse(WorkingTime workingTime) {
        WorkingTimeResponse response = new WorkingTimeResponse();
        response.setId(workingTime.getId());
        response.setEmployeeId(workingTime.getEmployee().getId());
        response.setStartTime(workingTime.getStartTime());
        response.setEndTime(workingTime.getEndTime());
        return response;
    }

    /**
     * Checks whether the requested working time overlaps with any already existing shifts
     * for the given employee.
     *
     * @param request the new working time request
     * @return true if there is an overlap, false otherwise
     */

    private boolean workingTimeOverlaps(WorkingTimeRequest request) {
        return workingTimeRepository.findByEmployeeId(request.getEmployeeId()).stream()
                .anyMatch(workingTime -> !workingTime.getEndTime().isBefore(request.getStartTime())
                                         && !workingTime.getStartTime().isAfter(request.getEndTime()));
    }
}
