package com.employeeservice.mcp.tools;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Employee Tools - MCP-exposed CRUD operations for employees.
 * 
 * These tools are automatically discovered and exposed via the MCP protocol,
 * allowing AI assistants (Claude, ChatGPT, etc.) to invoke them.
 */
@Component
public class EmployeeTools {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeTools.class);

    @Autowired
    private WebClient employeeServiceWebClient;

    @Autowired
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    /**
     * Create a new employee in the system.
     */
    @Tool(name = "create_employee", description = "Create a new employee in the Employee Management System. Returns the created employee details including their assigned ID.")
    public String createEmployee(
            @ToolParam(description = "First name of the employee") String firstName,
            @ToolParam(description = "Last name of the employee") String lastName,
            @ToolParam(description = "Department name where the employee will work (e.g., Engineering, Sales, Marketing)") String departmentName,
            @ToolParam(description = "Email address of the employee. If not provided, will be auto-generated as firstname.lastname@company.com", required = false) String email,
            @ToolParam(description = "Annual salary in USD. Defaults to 50000 if not specified", required = false) BigDecimal salary,
            @ToolParam(description = "Phone number of the employee", required = false) String phoneNumber,
            @ToolParam(description = "City where the employee is located", required = false) String city,
            @ToolParam(description = "State/Province where the employee is located", required = false) String state,
            @ToolParam(description = "Postal/ZIP code", required = false) String pinCode,
            @ToolParam(description = "Country where the employee is located", required = false) String country) {

        logger.info("MCP Tool: create_employee called for {} {}", firstName, lastName);

        try {
            Map<String, Object> employeeDto = new HashMap<>();
            employeeDto.put("firstName", firstName);
            employeeDto.put("lastName", lastName);

            // Generate email if not provided
            if (email == null || email.isBlank()) {
                email = firstName.toLowerCase() + "." + lastName.toLowerCase() + "@company.com";
            }
            employeeDto.put("email", email);

            // Set default salary if not provided
            if (salary == null) {
                salary = new BigDecimal("50000");
            }
            employeeDto.put("salary", salary);

            // Add optional fields
            if (phoneNumber != null)
                employeeDto.put("phoneNumber", phoneNumber);
            if (city != null)
                employeeDto.put("city", city);
            if (state != null)
                employeeDto.put("state", state);
            if (pinCode != null)
                employeeDto.put("pinCode", pinCode);
            if (country != null)
                employeeDto.put("country", country);
            if (departmentName != null)
                employeeDto.put("departmentName", departmentName);

            Object result = employeeServiceWebClient.post()
                    .uri("/api/v1/employees")
                    .bodyValue(employeeDto)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            logger.info("Employee created successfully: {}", result);
            return "Employee created successfully: " + result.toString();

        } catch (WebClientResponseException e) {
            logger.error("Failed to create employee: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Failed to create employee: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            logger.error("Error creating employee", e);
            return "Error creating employee: " + e.getMessage();
        }
    }

    @Tool(
            name = "bulk_create_employees",
            description = """
        Create multiple employees at once in the Employee Management System.
        Accepts a JSON array of employee objects. Each employee must include `firstName`, `lastName`, and `departmentName`.
        Optional fields: `email`, `salary`, `phoneNumber`, `city`, `state`, `pinCode`, `country`.
        Returns the list of created employees with assigned IDs.
        """
    )
    public String bulkCreateEmployees(@ToolParam(
            description = """
            A JSON string representing an array of employee objects. Example:
            [
              { "firstName": "Alice", "lastName": "Smith", "departmentName": "Engineering", "salary": 85000 },
              { "firstName": "Bob", "lastName": "Jones", "departmentName": "Marketing", "email": "bob.j@company.com" }
            ]
            """)
                                      String employeesJson) {

        logger.info("MCP Tool: bulk_create_employees called with {} characters", employeesJson.length());

        try {
            // Parse JSON into List<Map<String, Object>>
            ObjectMapper objectMapper = new ObjectMapper();
            List<Map<String, Object>> employeeList = objectMapper.readValue(
                    employeesJson,
                    new TypeReference<List<Map<String, Object>>>() {}
            );

            // Validate minimum required fields
            for (int i = 0; i < employeeList.size(); i++) {
                Map<String, Object> emp = employeeList.get(i);
                if (emp.get("firstName") == null || emp.get("lastName") == null || emp.get("departmentName") == null) {
                    return "Error in employee #" + (i + 1) + ": Missing required fields (firstName, lastName, departmentName).";
                }
            }

            // Call bulk API
            Object result = employeeServiceWebClient.post()
                    .uri("/api/v1/employees/bulk")
                    .bodyValue(employeeList)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            logger.info("Bulk creation successful. Created {} employees.", employeeList.size());
            return "Successfully created " + employeeList.size() + " employees: " + objectMapper.writeValueAsString(result);

        } catch (WebClientResponseException e) {
            String errorMsg = "HTTP " + e.getStatusCode() + ": " + e.getResponseBodyAsString();
            logger.error("Bulk employee creation failed: {}", errorMsg);
            return "Failed to create employees: " + errorMsg;

        } catch (JsonProcessingException e) {
            logger.error("Invalid JSON input", e);
            return "Invalid JSON format: " + e.getMessage();

        } catch (Exception e) {
            logger.error("Unexpected error in bulk_create_employees", e);
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Get details of a specific employee by their ID.
     */
    @Tool(name = "get_employee", description = "Get detailed information about a specific employee by their unique ID (UUID)")
    public String getEmployee(
            @ToolParam(description = "The unique identifier (UUID) of the employee to retrieve") String employeeId) {

        logger.info("MCP Tool: get_employee called for ID: {}", employeeId);

        try {
            Object result = employeeServiceWebClient.get()
                    .uri("/api/v1/employees/{id}", employeeId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Employee details: " + result.toString();

        } catch (WebClientResponseException.NotFound e) {
            return "Employee not found with ID: " + employeeId;
        } catch (WebClientResponseException e) {
            logger.error("Failed to get employee: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Failed to get employee: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            logger.error("Error getting employee", e);
            return "Error getting employee: " + e.getMessage();
        }
    }

    /**
     * List all employees in the system.
     */
    @Tool(name = "list_employees", description = "List all employees in the system. Returns a summary of all employees.")
    public String listEmployees() {

        logger.info("MCP Tool: list_employees called");

        try {
            String jsonResult = employeeServiceWebClient.get()
                    .uri("/api/v1/employees")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            if (jsonResult == null || jsonResult.isBlank()) {
                return "No employees found.";
            }

            List<Map<String, Object>> employees = objectMapper.readValue(jsonResult,
                    new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {
                    });

            if (employees.isEmpty()) {
                return "No employees found.";
            }

            StringBuilder sb = new StringBuilder("Found " + employees.size() + " employees:\n");
            for (Map<String, Object> emp : employees) {
                String name = emp.getOrDefault("firstName", "") + " " + emp.getOrDefault("lastName", "");
                String email = (String) emp.getOrDefault("email", "N/A");
                String id = (String) emp.getOrDefault("id", "N/A");

                String deptName = "Unknown";
                Object deptObj = emp.get("department");
                if (deptObj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> deptMap = (Map<String, Object>) deptObj;
                    deptName = (String) deptMap.getOrDefault("name", "Unknown");
                }

                sb.append(String.format("- %s (Dept: %s) | Email: %s | ID: %s\n", name, deptName, email, id));
            }
            return sb.toString();

        } catch (WebClientResponseException e) {
            logger.error("Failed to list employees: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Failed to list employees: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            logger.error("Error listing employees", e);
            return "Error listing employees: " + e.getMessage();
        }
    }

    /**
     * Delete an employee from the system.
     */
    @Tool(name = "delete_employee", description = "Delete an employee from the system permanently. This action cannot be undone.")
    public String deleteEmployee(
            @ToolParam(description = "The unique identifier (UUID) of the employee to delete") String employeeId) {

        logger.info("MCP Tool: delete_employee called for ID: {}", employeeId);

        try {
            employeeServiceWebClient.delete()
                    .uri("/api/v1/employees/{id}", employeeId)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

            return "Employee with ID " + employeeId + " has been deleted successfully.";

        } catch (WebClientResponseException.NotFound e) {
            return "Employee not found with ID: " + employeeId;
        } catch (WebClientResponseException e) {
            logger.error("Failed to delete employee: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Failed to delete employee: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            logger.error("Error deleting employee", e);
            return "Error deleting employee: " + e.getMessage();
        }
    }

    /**
     * Update an employee's salary.
     */
    @Tool(name = "update_employee_salary", description = "Update the annual salary of an existing employee")
    public String updateEmployeeSalary(
            @ToolParam(description = "The unique identifier (UUID) of the employee") String employeeId,
            @ToolParam(description = "The new annual salary in USD") BigDecimal salary) {

        logger.info("MCP Tool: update_employee_salary called for ID: {} with salary: {}", employeeId, salary);

        try {
            Map<String, Object> salaryUpdate = Map.of("salary", salary);

            Object result = employeeServiceWebClient.put()
                    .uri("/api/v1/employees/{id}/salary", employeeId)
                    .bodyValue(salaryUpdate)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Salary updated successfully for employee " + employeeId + ". New salary: $" + salary;

        } catch (WebClientResponseException.NotFound e) {
            return "Employee not found with ID: " + employeeId;
        } catch (WebClientResponseException e) {
            logger.error("Failed to update salary: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "Failed to update salary: " + e.getResponseBodyAsString();
        } catch (Exception e) {
            logger.error("Error updating salary", e);
            return "Error updating salary: " + e.getMessage();
        }
    }

    /**
     * Update an employee's personal information.
     */
    @Tool(name = "update_personal_info", description = "Update personal details of an employee like name, email, phone, address.")
    public String updatePersonalInfo(
            @ToolParam(description = "The unique identifier (UUID) of the employee") String employeeId,
            @ToolParam(description = "First name", required = false) String firstName,
            @ToolParam(description = "Last name", required = false) String lastName,
            @ToolParam(description = "Email address", required = false) String email,
            @ToolParam(description = "Phone number", required = false) String phoneNumber,
            @ToolParam(description = "City", required = false) String city,
            @ToolParam(description = "State", required = false) String state,
            @ToolParam(description = "Postal/ZIP code", required = false) String pinCode,
            @ToolParam(description = "Country", required = false) String country) {

        logger.info("MCP Tool: update_personal_info called for ID: {}", employeeId);

        try {
            Map<String, Object> updateDto = new HashMap<>();
            if (firstName != null)
                updateDto.put("firstName", firstName);
            if (lastName != null)
                updateDto.put("lastName", lastName);
            if (email != null)
                updateDto.put("email", email);
            if (phoneNumber != null)
                updateDto.put("phoneNumber", phoneNumber);
            if (city != null)
                updateDto.put("city", city);
            if (state != null)
                updateDto.put("state", state);
            if (pinCode != null)
                updateDto.put("pinCode", pinCode);
            if (country != null)
                updateDto.put("country", country);

            Object result = employeeServiceWebClient.put()
                    .uri("/api/v1/employees/{id}/personal-info", employeeId)
                    .bodyValue(updateDto)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Personal info updated successfully: " + result.toString();

        } catch (WebClientResponseException.NotFound e) {
            return "Employee not found with ID: " + employeeId;
        } catch (Exception e) {
            logger.error("Error updating personal info", e);
            return "Error updating personal info: " + e.getMessage();
        }
    }

    /**
     * Assign an employee to a department.
     */
    @Tool(name = "assign_department", description = "Assign an employee to a specific department.")
    public String assignDepartment(
            @ToolParam(description = "The unique identifier (UUID) of the employee") String employeeId,
            @ToolParam(description = "The unique identifier (UUID) of the department") String departmentId) {

        logger.info("MCP Tool: assign_department called. Employee: {}, Department: {}", employeeId, departmentId);

        try {
            Object result = employeeServiceWebClient.put()
                    .uri("/api/v1/employees/{employeeId}/department/{departmentId}", employeeId, departmentId)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Employee assigned to department successfully: " + result.toString();

        } catch (WebClientResponseException.NotFound e) {
            return "Employee or Department not found.";
        } catch (Exception e) {
            logger.error("Error assigning department", e);
            return "Error assigning department: " + e.getMessage();
        }
    }

    /**
     * Search employees by simple criteria.
     */
    @Tool(name = "search_employees", description = "Search for employees by name or department ID.")
    public String searchEmployees(
            @ToolParam(description = "First name to search for (partial match)", required = false) String firstName,
            @ToolParam(description = "Last name to search for (partial match)", required = false) String lastName,
            @ToolParam(description = "Department ID filter", required = false) String departmentId) {

        logger.info("MCP Tool: search_employees called");

        try {
            Object result = employeeServiceWebClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/v1/employees/search")
                            .queryParam("firstName", firstName)
                            .queryParam("lastName", lastName)
                            .queryParam("departmentId", departmentId)
                            .build())
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Search results: " + result.toString();
        } catch (Exception e) {
            logger.error("Error searching employees", e);
            return "Error searching employees: " + e.getMessage();
        }
    }

    /**
     * Get employee by Email.
     */
    @Tool(name = "get_employee_by_email", description = "Find an employee by their email address.")
    public String getEmployeeByEmail(
            @ToolParam(description = "Email address to search for") String email) {

        logger.info("MCP Tool: get_employee_by_email called for: {}", email);

        try {
            Object result = employeeServiceWebClient.get()
                    .uri("/api/v1/employees/email/{email}", email)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Employee found: " + result.toString();
        } catch (WebClientResponseException.NotFound e) {
            return "No employee found with email: " + email;
        } catch (Exception e) {
            logger.error("Error getting employee by email", e);
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Get employees by salary range.
     */
    @Tool(name = "get_employees_by_salary_range", description = "Find employees whose salary falls within a specific range.")
    public String getEmployeesBySalaryRange(
            @ToolParam(description = "Minimum salary") BigDecimal minSalary,
            @ToolParam(description = "Maximum salary") BigDecimal maxSalary) {

        logger.info("MCP Tool: get_employees_by_salary_range called. Min: {}, Max: {}", minSalary, maxSalary);

        try {
            Object result = employeeServiceWebClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/v1/employees/salary-range")
                            .queryParam("minSalary", minSalary)
                            .queryParam("maxSalary", maxSalary)
                            .build())
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Employees in salary range: " + result.toString();
        } catch (Exception e) {
            logger.error("Error getting employees by salary range", e);
            return "Error: " + e.getMessage();
        }
    }

    /**
     * Complex search for employees.
     */
    @Tool(name = "search_employees_complex", description = "Advanced search for employees using multiple criteria like location, salary range, and department.")
    public String searchEmployeesComplex(
            @ToolParam(description = "First name", required = false) String firstName,
            @ToolParam(description = "Last name", required = false) String lastName,
            @ToolParam(description = "Email", required = false) String email,
            @ToolParam(description = "Minimum Salary", required = false) BigDecimal salaryFrom,
            @ToolParam(description = "Maximum Salary", required = false) BigDecimal salaryTo,
            @ToolParam(description = "City", required = false) String city,
            @ToolParam(description = "State", required = false) String state,
            @ToolParam(description = "Country", required = false) String country,
            @ToolParam(description = "Department Name", required = false) String departmentName) {

        logger.info("MCP Tool: search_employees_complex called");

        try {
            Map<String, Object> criteria = new HashMap<>();
            if (firstName != null)
                criteria.put("firstName", firstName);
            if (lastName != null)
                criteria.put("lastName", lastName);
            if (email != null)
                criteria.put("email", email);
            if (salaryFrom != null)
                criteria.put("salaryFrom", salaryFrom);
            if (salaryTo != null)
                criteria.put("salaryTo", salaryTo);
            if (city != null)
                criteria.put("city", city);
            if (state != null)
                criteria.put("state", state);
            if (country != null)
                criteria.put("country", country);
            if (departmentName != null)
                criteria.put("departmentName", departmentName);

            Object result = employeeServiceWebClient.post()
                    .uri("/api/v1/employees/search/complex")
                    .bodyValue(criteria)
                    .retrieve()
                    .bodyToMono(Object.class)
                    .block();

            return "Complex search results: " + result.toString();
        } catch (Exception e) {
            logger.error("Error in complex search", e);
            return "Error: " + e.getMessage();
        }
    }
}
