package com.eprocurement.user_service.service;

import com.eprocurement.user_service.dto.DepartmentDto;
import com.eprocurement.user_service.entity.Department;
import com.eprocurement.user_service.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Transactional
    public DepartmentDto createDepartment(DepartmentDto request) {
        if (departmentRepository.findByCode(request.getCode()).isPresent()) {
            throw new RuntimeException("Department code already exists");
        }

        Department department = Department.builder()
                .code(request.getCode())
                .name(request.getName())
                .budgetOwner(request.getBudgetOwner())
                .isActive(true)
                .build();

        department = departmentRepository.save(department);
        return mapToDto(department);
    }

    public List<DepartmentDto> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public DepartmentDto updateDepartment(UUID id, DepartmentDto request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));

        department.setName(request.getName());
        department.setBudgetOwner(request.getBudgetOwner());
        // Code is usually not updatable or requires checks, skipping for now as per
        // requirement focus on budget owner

        return mapToDto(departmentRepository.save(department));
    }

    private DepartmentDto mapToDto(Department dept) {
        return DepartmentDto.builder()
                .id(dept.getId())
                .code(dept.getCode())
                .name(dept.getName())
                .budgetOwner(dept.getBudgetOwner())
                .build();
    }
}
