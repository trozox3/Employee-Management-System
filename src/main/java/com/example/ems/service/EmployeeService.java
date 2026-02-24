package com.example.ems.service;

import com.example.ems.dto.EmployeeRequest;
import com.example.ems.dto.EmployeeResponse;
import com.example.ems.entity.EmploymentStatus;
import org.springframework.data.domain.Page;

public interface EmployeeService {
    EmployeeResponse createEmployee(EmployeeRequest request);

    EmployeeResponse getEmployeeById(Long employeeId);

    Page<EmployeeResponse> getEmployees(Long departmentId, EmploymentStatus status, int page, int size, String sortBy, String sortDir);

    EmployeeResponse updateEmployee(Long employeeId, EmployeeRequest request);

    void deleteEmployee(Long employeeId);
}
