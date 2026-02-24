package com.example.ems.dto;

import com.example.ems.entity.EmploymentStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        String jobTitle,
        BigDecimal salary,
        LocalDate hireDate,
        EmploymentStatus status,
        DepartmentResponse department
) {
}
