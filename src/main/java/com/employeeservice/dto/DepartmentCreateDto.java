package com.employeeservice.dto;

public class DepartmentCreateDto {
    private String name;

    public DepartmentCreateDto(String name) {
        this.name = name;
    }

    public DepartmentCreateDto() {}


    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}