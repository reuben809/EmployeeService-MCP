package com.employeeservice.mcp.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Department Tools - MCP-exposed CRUD operations for departments.
 */
@Component
public class DepartmentTools {

    private static final Logger logger = LoggerFactory.getLogger(DepartmentTools.class);

    @Autowired
    private WebClient employeeServiceWebClient;

    @Autowired
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    /**
     * Create a new department.
     */
    @Tool(name = "create_department", description = "Create a new department in the Employee Management System.")
    public String createDepartment(
            @ToolParam(description = "Name of the department (e.g., Engineering, HR)") String name) {

        logger.info("MCP Tool: create_department called for {}", name);

        try {
            Map<String, Object> departmentDto = new HashMap<>();
            departmentDto.put("name", name);

            Object result = employeeServiceWebClient.post()
                    .uri("/api/v1/departments")
                    .bodyValue(departmentDto)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Department created successfully: " + result.toString();

        } catch (WebClientResponseException e) {
            logger.error("Failed to create department: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Failed to create department: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            logger.error("Error creating department", e);
            return "Error creating department: " + e.getMessage();
        }
    }

    /**
     * Get department details by ID.
     */
    @Tool(name = "get_department", description = "Get details of a specific department by its ID.")
    public String getDepartment(
            @ToolParam(description = "The unique identifier (UUID) of the department") String departmentId) {

        logger.info("MCP Tool: get_department called for ID: {}", departmentId);

        try {
            Object result = employeeServiceWebClient.get()
                    .uri("/api/v1/departments/{id}", departmentId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Department details: " + result.toString();

        } catch (WebClientResponseException.NotFound e) {
            return "Department not found with ID: " + departmentId;
        } catch (WebClientResponseException e) {
            logger.error("Failed to get department: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Failed to get department: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            logger.error("Error getting department", e);
            return "Error getting department: " + e.getMessage();
        }
    }

    /**
     * List all departments.
     */
    @Tool(name = "list_departments", description = "List all departments in the system.")
    public String listDepartments() {

        logger.info("MCP Tool: list_departments called");

        try {
            String jsonResult = employeeServiceWebClient.get()
                    .uri("/api/v1/departments")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (jsonResult == null || jsonResult.isBlank()) {
                return "No departments found.";
            }

            List<Map<String, Object>> departments = objectMapper.readValue(jsonResult,
                    new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {
                    });

            if (departments.isEmpty()) {
                return "No departments found.";
            }

            StringBuilder sb = new StringBuilder("Found " + departments.size() + " departments:\n");
            for (Map<String, Object> dept : departments) {
                String name = (String) dept.getOrDefault("name", "Unknown");
                String id = (String) dept.getOrDefault("id", "N/A");
                sb.append(String.format("- %s (ID: %s)\n", name, id));
            }
            return sb.toString();

        } catch (WebClientResponseException e) {
            logger.error("Failed to list departments: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Failed to list departments: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            logger.error("Error listing departments", e);
            return "Error listing departments: " + e.getMessage();
        }
    }

    /**
     * Update a department.
     */
    @Tool(name = "update_department", description = "Update an existing department's name.")
    public String updateDepartment(
            @ToolParam(description = "The unique identifier (UUID) of the department") String departmentId,
            @ToolParam(description = "The new name for the department") String name) {

        logger.info("MCP Tool: update_department called for ID: {}", departmentId);

        try {
            Map<String, Object> departmentDto = new HashMap<>();
            departmentDto.put("name", name);

            Object result = employeeServiceWebClient.put()
                    .uri("/api/v1/departments/{id}", departmentId)
                    .bodyValue(departmentDto)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Department updated successfully: " + result.toString();

        } catch (WebClientResponseException.NotFound e) {
            return "Department not found with ID: " + departmentId;
        } catch (WebClientResponseException e) {
            logger.error("Failed to update department: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Failed to update department: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            logger.error("Error updating department", e);
            return "Error updating department: " + e.getMessage();
        }
    }

    /**
     * Delete a department.
     */
    @Tool(name = "delete_department", description = "Delete a department from the system.")
    public String deleteDepartment(
            @ToolParam(description = "The unique identifier (UUID) of the department") String departmentId) {

        logger.info("MCP Tool: delete_department called for ID: {}", departmentId);

        try {
            employeeServiceWebClient.delete()
                    .uri("/api/v1/departments/{id}", departmentId)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

            return "Department with ID " + departmentId + " has been deleted successfully.";

        } catch (WebClientResponseException.NotFound e) {
            return "Department not found with ID: " + departmentId;
        } catch (WebClientResponseException e) {
            logger.error("Failed to delete department: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Failed to delete department: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            logger.error("Error deleting department", e);
            return "Error deleting department: " + e.getMessage();
        }
    }
}
