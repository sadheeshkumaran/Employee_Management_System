package com.example.employeemanagement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EmployeeRequest(
        @NotNull Long employeeId,
        @NotBlank @Size(max = 20) String departmentCode,
        @NotBlank @Size(max = 100) String employeeName,
        @NotBlank @Email @Size(max = 150) String email,
        @NotNull @DecimalMin("0.0") BigDecimal salary
) {
}
