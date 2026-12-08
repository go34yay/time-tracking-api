package com.timetracking.dto.employee;

import com.timetracking.entity.Role;
import lombok.Data;

@Data
public class EmployeeResponse {
    private Long id;
    private String name;
    private Role role;
}
