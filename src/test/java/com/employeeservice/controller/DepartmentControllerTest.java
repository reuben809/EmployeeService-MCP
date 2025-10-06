package com.employeeservice.controller;


import com.employeeservice.dto.DepartmentCreateDto;
import com.employeeservice.entity.Department;
import com.employeeservice.repository.DepartmentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class DepartmentControllerTest {

    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    // This test is good, using DepartmentCreateDto makes it more realistic
    @Test
    @WithMockUser
    void createDepartment_shouldSaveDepartmentAndReturnIt() throws Exception {
        DepartmentCreateDto createDto = new DepartmentCreateDto();
        createDto.setName("Marketing Department");

        mockMvc.perform(post("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Marketing Department"));

        assertEquals(1, departmentRepository.count());
        assertEquals("Marketing Department", departmentRepository.findAll().get(0).getName());
    }

    @Test
    @WithMockUser
    void createDepartment_withEmptyName_shouldReturnBadRequest() throws Exception {
        DepartmentCreateDto createDto = new DepartmentCreateDto();
        createDto.setName(""); // Invalid name

        mockMvc.perform(post("/api/v1/departments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void getAllDepartments_shouldReturnListOfDepartments() throws Exception {
        // ✅ CORRECTED: Use the default constructor and setters
        Department dept1 = new Department();
        dept1.setName("HR Department");
        departmentRepository.save(dept1);

        Department dept2 = new Department();
        dept2.setName("IT Department");
        departmentRepository.save(dept2);

        mockMvc.perform(get("/api/v1/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("HR Department"))
                .andExpect(jsonPath("$[1].name").value("IT Department"));
    }

    @Test
    @WithMockUser
    void getDepartmentById_shouldReturnDepartment_whenExists() throws Exception {
        // ✅ CORRECTED: Use the default constructor and setters
        Department department = new Department();
        department.setName("Finance Department");
        Department saved = departmentRepository.save(department);

        mockMvc.perform(get("/api/v1/departments/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId().toString()))
                .andExpect(jsonPath("$.name").value("Finance Department"));
    }

    @Test
    @WithMockUser
    void getDepartmentById_shouldReturnNotFound_whenDepartmentDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/v1/departments/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void updateDepartment_shouldUpdateAndReturnDepartment() throws Exception {
        // ✅ CORRECTED: Use the default constructor and setters
        Department department = new Department();
        department.setName("Sales Department");
        Department saved = departmentRepository.save(department);

        DepartmentCreateDto updateDto = new DepartmentCreateDto();
        updateDto.setName("Updated Sales Department");

        mockMvc.perform(put("/api/v1/departments/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Sales Department"));

        Optional<Department> updated = departmentRepository.findById(saved.getId());
        assertTrue(updated.isPresent());
        assertEquals("Updated Sales Department", updated.get().getName());
    }

    @Test
    @WithMockUser
    void updateDepartment_shouldReturnNotFound_whenDepartmentDoesNotExist() throws Exception {
        DepartmentCreateDto updateDto = new DepartmentCreateDto();
        updateDto.setName("Non-existent Department");

        mockMvc.perform(put("/api/v1/departments/{id}", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void deleteDepartment_shouldRemoveDepartmentFromDatabase() throws Exception {
        // ✅ CORRECTED: Use the default constructor and setters
        Department department = new Department();
        department.setName("Customer Service");
        Department saved = departmentRepository.save(department);

        mockMvc.perform(delete("/api/v1/departments/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        assertFalse(departmentRepository.findById(saved.getId()).isPresent());
    }

    @Test
    @WithMockUser
    void deleteDepartment_shouldReturnNotFound_whenDepartmentDoesNotExist() throws Exception {
        mockMvc.perform(delete("/api/v1/departments/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}












