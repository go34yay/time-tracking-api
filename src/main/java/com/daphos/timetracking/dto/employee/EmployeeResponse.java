package com.daphos.timetracking.dto.employee;

import com.daphos.timetracking.entity.Role;
import lombok.Data;

@Data
public class EmployeeResponse {
    private Long id;
    private String name;
    private Role role;
}
