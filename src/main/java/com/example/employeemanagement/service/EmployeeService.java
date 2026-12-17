package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.dto.EmployeeUpdateRequest;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.EmployeeId;
import com.example.employeemanagement.exception.DuplicateResourceException;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeService {
    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        EmployeeId id = new EmployeeId(request.employeeId(), request.departmentCode());
        if (repository.existsById(id)) {
            throw new DuplicateResourceException("Employee already exists for this employee ID and department.");
        }
        if (repository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email address is already in use.");
        }
        Employee employee = new Employee(id, request.employeeName(), request.email(), request.salary());
        return toResponse(repository.save(employee));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse get(Long employeeId, String departmentCode) {
        return toResponse(find(employeeId, departmentCode));
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public EmployeeResponse update(Long employeeId, String departmentCode, EmployeeRequest request) {
        Employee employee = find(employeeId, departmentCode);

        EmployeeId requestedId = new EmployeeId(request.employeeId(), request.departmentCode());
        if (!requestedId.equals(employee.getId())) {
            throw new IllegalArgumentException("Composite primary key cannot be changed during update.");
        }

        if (!employee.getEmail().equalsIgnoreCase(request.email())
                && repository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email address is already in use.");
        }

        employee.setEmployeeName(request.employeeName());
        employee.setEmail(request.email());
        employee.setSalary(request.salary());
        return toResponse(repository.save(employee));
    }

    @Transactional
    public EmployeeResponse partialUpdate(Long employeeId, String departmentCode, EmployeeUpdateRequest request) {
        Employee employee = find(employeeId, departmentCode);

        if (request.employeeName() == null && request.email() == null && request.salary() == null) {
            throw new IllegalArgumentException("Provide at least one field to update: employeeName, email, or salary.");
        }

        if (request.employeeName() != null) {
            employee.setEmployeeName(request.employeeName());
        }
        if (request.email() != null && !employee.getEmail().equalsIgnoreCase(request.email())) {
            if (repository.existsByEmail(request.email())) {
                throw new DuplicateResourceException("Email address is already in use.");
            }
            employee.setEmail(request.email());
        }
        if (request.salary() != null) {
            employee.setSalary(request.salary());
        }
        return toResponse(repository.save(employee));
    }

    @Transactional
    public void delete(Long employeeId, String departmentCode) {
        Employee employee = find(employeeId, departmentCode);
        repository.delete(employee);
    }

    private Employee find(Long employeeId, String departmentCode) {
        EmployeeId id = new EmployeeId(employeeId, departmentCode);
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found."));
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId().getEmployeeId(),
                employee.getId().getDepartmentCode(),
                employee.getEmployeeName(),
                employee.getEmail(),
                employee.getSalary()
        );
    }
}
