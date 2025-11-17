package com.daphos.timetracking.service;

import com.daphos.timetracking.dto.employee.EmployeeRequest;
import com.daphos.timetracking.dto.employee.EmployeeResponse;
import com.daphos.timetracking.entity.Employee;
import com.daphos.timetracking.entity.Role;
import com.daphos.timetracking.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EmployeeService using Mockito to mock the repository.
 * Covers creation, retrieval, update, and filtering employees by role.
 */

class EmployeeServiceTest {

    private EmployeeRepository employeeRepository;
    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        employeeRepository = mock(EmployeeRepository.class);
        employeeService = new EmployeeService(employeeRepository);
    }

    @Test
    void testCreateEmployee() {
        EmployeeRequest request = new EmployeeRequest();
        request.setName("Heinrich");
        request.setRole(Role.DOCTOR);

        Employee savedEmployee = new Employee(1L, "Heinrich", Role.DOCTOR, null, null);
        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);

        EmployeeResponse response = employeeService.createEmployee(request);

        assertEquals("Heinrich", response.getName());
        assertEquals(Role.DOCTOR, response.getRole());
        verify(employeeRepository, times(1)).save(any(Employee.class));
    }

    @Test
    void testFindById() {
        Employee employee = new Employee(1L, "Johannes", Role.ADMIN, "admin@admin.com", "-");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeResponse response = employeeService.findById(1L);

        assertEquals("Johannes", response.getName());
        assertEquals(Role.ADMIN, response.getRole());
    }

    @Test
    void testFindByIdThrowsNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> employeeService.findById(99L));
    }

    @Test
    void testUpdateEmployee() {
        Employee existingEmployee = new Employee(1L, "Lars", Role.NURSE, null, null);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existingEmployee));

        EmployeeRequest request = new EmployeeRequest();
        request.setName("Lars Weber");
        request.setRole(Role.TECHNICIAN);

        EmployeeResponse response = employeeService.updateEmployee(1L, request);

        assertEquals("Lars Weber", response.getName());
        assertEquals(Role.TECHNICIAN, response.getRole());
    }

    @Test
    void testFindAllEmployeesByRole() {
        List<Employee> employees = List.of(
                new Employee(1L, "Heinrich", Role.DOCTOR, null, null),
                new Employee(2L, "Lars", Role.ADMIN, null, null),
                new Employee(3L, "Anna", Role.DOCTOR, null, null)
        );
        when(employeeRepository.findAll()).thenReturn(employees);

        List<EmployeeResponse> employeeResponseList = employeeService.findAllEmployeesByRole(Role.DOCTOR);

        assertEquals(2, employeeResponseList.size());
        assertEquals("Heinrich", employeeResponseList.get(0).getName());
        assertEquals("Anna", employeeResponseList.get(1).getName());
    }
}