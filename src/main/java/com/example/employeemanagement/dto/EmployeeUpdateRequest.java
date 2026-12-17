package com.example.employeemanagement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Partial update (PATCH) request: every field is optional.
 * A null field means "not provided" and is left unchanged;
 * a non-null field is validated and applied.
 * The composite key (employeeId, departmentCode) is taken from the URL
 * and cannot be changed through this DTO.
 */
public record EmployeeUpdateRequest(
        @Size(max = 100)
        @Pattern(regexp = "^(?!\\s*$).+", message = "must not be blank")
        String employeeName,

        @Email
        @Size(max = 150)
        String email,

        @DecimalMin("0.0")
        BigDecimal salary
) {
}
