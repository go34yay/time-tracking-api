package com.daphos.timetracking.service;

import com.daphos.timetracking.dto.employee.EmployeeRequest;
import com.daphos.timetracking.dto.employee.EmployeeResponse;
import com.daphos.timetracking.entity.Employee;
import com.daphos.timetracking.entity.Role;
import com.daphos.timetracking.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing employee CRUD operations and converting between entity and DTO
 */

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public EmployeeResponse createEmployee(EmployeeRequest request) {
        Employee employee = new Employee();
        employee.setName(request.getName());
        employee.setRole(request.getRole());
        employeeRepository.save(employee);
        return toResponse(employee);
    }

    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id).orElseThrow(() -> new RuntimeException("Employee not found"));
        employee.setName(request.getName());
        employee.setRole(request.getRole());
        employeeRepository.save(employee);
        return toResponse(employee);
    }

    public void deleteEmployee(Long id) {
        employeeRepository.deleteById(id);
    }

    public Employee findEntityById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    public EmployeeResponse findById(Long id) {
        return toResponse(employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found")));
    }

    public EmployeeResponse findByName(String name) {
        return toResponse(employeeRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Employee not found")));
    }

    public List<EmployeeResponse> findAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<EmployeeResponse> findAllEmployeesByRole(Role role) {
        return employeeRepository.findAll()
                .stream()
                .filter(employee -> employee.getRole().equals(role))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private EmployeeResponse toResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setName(employee.getName());
        response.setRole(employee.getRole());
        return response;
    }
}
