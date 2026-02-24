package com.example.ems.service.impl;

import com.example.ems.dto.DepartmentRequest;
import com.example.ems.dto.DepartmentResponse;
import com.example.ems.entity.Department;
import com.example.ems.exception.ConflictException;
import com.example.ems.exception.ResourceNotFoundException;
import com.example.ems.repository.DepartmentRepository;
import com.example.ems.service.DepartmentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Override
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        departmentRepository.findByNameIgnoreCase(request.name())
                .ifPresent(d -> {
                    throw new ConflictException("Department with name '" + request.name() + "' already exists");
                });

        Department department = Department.builder()
                .name(request.name())
                .description(request.description())
                .build();

        return toResponse(departmentRepository.save(department));
    }

    @Override
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public DepartmentResponse getDepartmentById(Long departmentId) {
        return toResponse(getDepartmentEntity(departmentId));
    }

    @Override
    public DepartmentResponse updateDepartment(Long departmentId, DepartmentRequest request) {
        Department department = getDepartmentEntity(departmentId);

        departmentRepository.findByNameIgnoreCase(request.name())
                .filter(existing -> !existing.getId().equals(departmentId))
                .ifPresent(d -> {
                    throw new ConflictException("Department with name '" + request.name() + "' already exists");
                });

        department.setName(request.name());
        department.setDescription(request.description());

        return toResponse(departmentRepository.save(department));
    }

    @Override
    public void deleteDepartment(Long departmentId) {
        Department department = getDepartmentEntity(departmentId);
        departmentRepository.delete(department);
    }

    private Department getDepartmentEntity(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + departmentId));
    }

    private DepartmentResponse toResponse(Department department) {
        return new DepartmentResponse(department.getId(), department.getName(), department.getDescription());
    }
}
