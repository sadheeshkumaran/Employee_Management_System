package com.example.employeemanagement.dto;

import java.math.BigDecimal;

public record EmployeeResponse(
        Long employeeId,
        String departmentCode,
        String employeeName,
        String email,
        BigDecimal salary
) {
}
