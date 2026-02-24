package com.example.ems.service.impl;

import com.example.ems.dto.DepartmentResponse;
import com.example.ems.dto.EmployeeRequest;
import com.example.ems.dto.EmployeeResponse;
import com.example.ems.entity.Department;
import com.example.ems.entity.Employee;
import com.example.ems.entity.EmploymentStatus;
import com.example.ems.exception.ConflictException;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.repository.DepartmentRepository;
import com.example.ems.repository.EmployeeRepository;
import com.example.ems.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        validateUniqueFields(request.email(), request.phoneNumber(), null);

        Department department = getDepartmentEntity(request.departmentId());

        Employee employee = Employee.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .jobTitle(request.jobTitle())
                .salary(request.salary())
                .hireDate(request.hireDate())
                .status(request.status())
                .department(department)
                .build();

        return toResponse(employeeRepository.save(employee));
    }

    @Override
    public EmployeeResponse getEmployeeById(Long employeeId) {
        return toResponse(getEmployeeEntity(employeeId));
    }

    @Override
    public Page<EmployeeResponse> getEmployees(Long departmentId, EmploymentStatus status, int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Employee> employeePage;
        if (departmentId != null && status != null) {
            employeePage = employeeRepository.findByDepartmentIdAndStatus(departmentId, status, pageable);
        } else if (departmentId != null) {
            employeePage = employeeRepository.findByDepartmentId(departmentId, pageable);
        } else if (status != null) {
            employeePage = employeeRepository.findByStatus(status, pageable);
        } else {
            employeePage = employeeRepository.findAll(pageable);
        }

        return employeePage.map(this::toResponse);
    }

    @Override
    public EmployeeResponse updateEmployee(Long employeeId, EmployeeRequest request) {
        Employee employee = getEmployeeEntity(employeeId);
        validateUniqueFields(request.email(), request.phoneNumber(), employee);

        Department department = getDepartmentEntity(request.departmentId());

        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setPhoneNumber(request.phoneNumber());
        employee.setJobTitle(request.jobTitle());
        employee.setSalary(request.salary());
        employee.setHireDate(request.hireDate());
        employee.setStatus(request.status());
        employee.setDepartment(department);

        return toResponse(employeeRepository.save(employee));
    }

    @Override
    public void deleteEmployee(Long employeeId) {
        Employee employee = getEmployeeEntity(employeeId);
        employeeRepository.delete(employee);
    }

    private void validateUniqueFields(String email, String phoneNumber, Employee existingEmployee) {
        boolean emailTaken = employeeRepository.existsByEmailIgnoreCase(email)
                && (existingEmployee == null || !existingEmployee.getEmail().equalsIgnoreCase(email));
        if (emailTaken) {
            throw new ConflictException("Employee with email '" + email + "' already exists");
        }

        boolean phoneTaken = employeeRepository.existsByPhoneNumber(phoneNumber)
                && (existingEmployee == null || !existingEmployee.getPhoneNumber().equals(phoneNumber));
        if (phoneTaken) {
            throw new ConflictException("Employee with phone number '" + phoneNumber + "' already exists");
        }
    }

    private Employee getEmployeeEntity(Long employeeId) {
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + employeeId));
    }

    private Department getDepartmentEntity(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + departmentId));
    }

    private EmployeeResponse toResponse(Employee employee) {
        Department department = employee.getDepartment();
        DepartmentResponse departmentResponse = new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription()
        );

        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getPhoneNumber(),
                employee.getJobTitle(),
                employee.getSalary(),
                employee.getHireDate(),
                employee.getStatus(),
                departmentResponse
        );
    }
}
