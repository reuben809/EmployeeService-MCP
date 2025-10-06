package com.employeeservice.dto;

import jakarta.validation.constraints.NotBlank;

public class DepartmentCreateDto
{
    @NotBlank(message = "Department name cannot be blank")
    private String name;

    public DepartmentCreateDto(String name) {
        this.name = name;
    }

    public DepartmentCreateDto() {}


    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}