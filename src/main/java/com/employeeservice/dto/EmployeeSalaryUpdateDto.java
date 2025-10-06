package com.employeeservice.dto;

import java.math.BigDecimal;

public class EmployeeSalaryUpdateDto {
    private BigDecimal salary;

    public EmployeeSalaryUpdateDto(BigDecimal salary) {
        this.salary = salary;
    }

    public EmployeeSalaryUpdateDto() {}

    // Getters and setters
    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }
}