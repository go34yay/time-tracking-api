package com.daphos.timetracking.service;

import com.daphos.timetracking.dto.workingtime.WorkingTimeRequest;
import com.daphos.timetracking.dto.workingtime.WorkingTimeResponse;
import com.daphos.timetracking.entity.Employee;
import com.daphos.timetracking.entity.Role;
import com.daphos.timetracking.entity.WorkingTime;
import com.daphos.timetracking.repository.EmployeeRepository;
import com.daphos.timetracking.repository.WorkingTimeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static java.time.LocalDateTime.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for WorkingTimeService using Mockito to mock the repository.
 * Covers creation, retrieval and update.
 */

class WorkingTimeServiceTest {

    private EmployeeRepository employeeRepository;
    private WorkingTimeRepository workingTimeRepository;
    private WorkingTimeService workingTimeService;

    @BeforeEach
    void setup() {
        employeeRepository = mock(EmployeeRepository.class);
        workingTimeRepository = mock(WorkingTimeRepository.class);
        workingTimeService = new WorkingTimeService(workingTimeRepository, new EmployeeService(employeeRepository));
    }

    @Test
    void testCreateWorkingTime() {
        Employee employee = new Employee(1L, "Verena", Role.DOCTOR, null, null);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        WorkingTimeRequest request = new WorkingTimeRequest();
        request.setEmployeeId(1L);
        request.setStartTime(now());
        request.setEndTime(now().plusHours(8));

        WorkingTime saved = new WorkingTime(1L, employee, request.getStartTime(), request.getEndTime());

        when(workingTimeRepository.save(any())).thenReturn(saved);
        when(workingTimeRepository.findByEmployeeId(1L)).thenReturn(List.of());

        assertDoesNotThrow(() -> workingTimeService.createWorkingTime(request));
        assertEquals(1L, workingTimeService.createWorkingTime(request).getEmployeeId());
    }

    @Test
    void testCreateWorkingTimeWithOverlap() {
        Employee employee = new Employee(1L, "Maria", Role.DOCTOR, null, null);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        WorkingTime existingWorkingTime = new WorkingTime(10L, employee, now(), now().plusHours(6));

        when(workingTimeRepository.findByEmployeeId(1L)).thenReturn(List.of(existingWorkingTime));

        WorkingTimeRequest request = new WorkingTimeRequest();
        request.setEmployeeId(1L);
        request.setStartTime(now().plusHours(4));
        request.setEndTime(now().plusHours(6));

        assertThrows(RuntimeException.class, () -> workingTimeService.createWorkingTime(request));
    }

    @Test
    void testUpdateWorkingTime() {
        Employee emp = new Employee(1L, "Anna", Role.DOCTOR, null, null);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(emp));

        WorkingTime existing = new WorkingTime(5L, emp, now().plusHours(1), now().plusHours(3));
        when(workingTimeRepository.findById(5L)).thenReturn(Optional.of(existing));

        WorkingTime other = new WorkingTime(6L, emp, now().plusHours(4), now().plusHours(6));
        when(workingTimeRepository.findByEmployeeId(1L)).thenReturn(List.of(other));

        WorkingTimeRequest updateRequest = new WorkingTimeRequest();
        updateRequest.setEmployeeId(1L);
        updateRequest.setStartTime(now().plusHours(1));
        updateRequest.setEndTime(now().plusHours(3));

        assertDoesNotThrow(() -> workingTimeService.updateWorkingTime(5L, updateRequest));

        verify(workingTimeRepository, times(1)).save(existing);
    }

    @Test
    void testUpdateWorkingTimeWithOverlap() {
        Employee emp = new Employee(1L, "Anna", Role.DOCTOR, null, null);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(emp));

        WorkingTime existing = new WorkingTime(5L, emp, now().plusHours(1), now().plusHours(3));
        when(workingTimeRepository.findById(5L)).thenReturn(Optional.of(existing));

        WorkingTime other = new WorkingTime(6L, emp, now().plusHours(2), now().plusHours(4));
        when(workingTimeRepository.findByEmployeeId(1L)).thenReturn(List.of(other));

        WorkingTimeRequest updateRequest = new WorkingTimeRequest();
        updateRequest.setEmployeeId(1L);
        updateRequest.setStartTime(now().plusHours(1));
        updateRequest.setEndTime(now().plusHours(3));

        assertThrows(RuntimeException.class, () -> workingTimeService.updateWorkingTime(5L, updateRequest));

        verify(workingTimeRepository, never()).save(any());
    }

    @Test
    void testFindById() {
        Employee emp = new Employee(1L, "Lars", Role.ADMIN, "admin@admin.com", "-");

        WorkingTime wt = new WorkingTime(5L, emp, now(), now());

        when(workingTimeRepository.findById(5L)).thenReturn(Optional.of(wt));

        WorkingTimeResponse response = workingTimeService.findById(5L);

        assertEquals(5L, response.getId());
        assertEquals(1L, response.getEmployeeId());
    }
}