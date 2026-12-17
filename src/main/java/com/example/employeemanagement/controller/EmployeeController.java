package com.example.employeemanagement.controller;

import com.example.employeemanagement.dto.EmployeeRequest;
import com.example.employeemanagement.dto.EmployeeResponse;
import com.example.employeemanagement.dto.EmployeeUpdateRequest;
import com.example.employeemanagement.service.CsvEmployeeService;
import com.example.employeemanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService employeeService;
    private final CsvEmployeeService csvEmployeeService;

    public EmployeeController(EmployeeService employeeService,
                              CsvEmployeeService csvEmployeeService) {
        this.employeeService = employeeService;
        this.csvEmployeeService = csvEmployeeService;
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employeeService.create(request));
    }

    @GetMapping
    public Page<EmployeeResponse> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be >= 0 and size must be between 1 and 100.");
        }
        return employeeService.getAll(PageRequest.of(
                page, size, Sort.by("id.employeeId").ascending()
        ));
    }

    @GetMapping("/{employeeId}/{departmentCode}")
    public EmployeeResponse getOne(@PathVariable Long employeeId,
                                   @PathVariable String departmentCode) {
        return employeeService.get(employeeId, departmentCode);
    }

    @PutMapping("/{employeeId}/{departmentCode}")
    public EmployeeResponse update(@PathVariable Long employeeId,
                                   @PathVariable String departmentCode,
                                   @Valid @RequestBody EmployeeRequest request) {
        return employeeService.update(employeeId, departmentCode, request);
    }

    @PatchMapping("/{employeeId}/{departmentCode}")
    public EmployeeResponse partialUpdate(@PathVariable Long employeeId,
                                          @PathVariable String departmentCode,
                                          @Valid @RequestBody EmployeeUpdateRequest request) {
        return employeeService.partialUpdate(employeeId, departmentCode, request);
    }

    @DeleteMapping("/{employeeId}/{departmentCode}")
    public ResponseEntity<Void> delete(@PathVariable Long employeeId,
                                       @PathVariable String departmentCode) {
        employeeService.delete(employeeId, departmentCode);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/upload")
    public CsvEmployeeService.UploadResult upload(@RequestPart("file") MultipartFile file)
            throws IOException {
        return csvEmployeeService.upload(file);
    }
}
