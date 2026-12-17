package com.example.employeemanagement.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EmployeeId implements Serializable {
    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "department_code", nullable = false, length = 20)
    private String departmentCode;

    public EmployeeId() {
    }

    public EmployeeId(Long employeeId, String departmentCode) {
        this.employeeId = employeeId;
        this.departmentCode = departmentCode;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmployeeId that)) return false;
        return Objects.equals(employeeId, that.employeeId)
                && Objects.equals(departmentCode, that.departmentCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(employeeId, departmentCode);
    }
}
