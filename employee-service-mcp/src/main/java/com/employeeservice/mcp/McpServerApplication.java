package com.employeeservice.mcp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

/**
 * Employee Service MCP Server
 * 
 * A Model Context Protocol (MCP) server that exposes Employee and Department
 * CRUD operations as tools for AI assistants like Claude, ChatGPT, etc.
 * 
 * Available Tools:
 * - create_employee: Create a new employee
 * - get_employee: Get employee by ID
 * - list_employees: List all employees
 * - delete_employee: Delete an employee
 * - update_employee_salary: Update employee salary
 * - create_department: Create a new department
 * - get_department: Get department by ID
 * - list_departments: List all departments
 * - update_department: Rename a department
 * - delete_department: Delete a department
 * 
 * Transport: SSE (Server-Sent Events) on /sse endpoint
 * Port: 8082
 * 
 * MCP Client Configuration:
 * {
 * "mcpServers": {
 * "employee-service": {
 * "type": "sse",
 * "url": "http://localhost:8082/sse"
 * }
 * }
 * }
 */
@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        HibernateJpaAutoConfiguration.class
})
public class McpServerApplication {

    private static final Logger logger = LoggerFactory.getLogger(McpServerApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(McpServerApplication.class, args);
        logger.info("========================================");
        logger.info("Employee Service MCP Server Started!");
        logger.info("SSE Endpoint: http://localhost:8082/sse");
        logger.info("========================================");
    }
}
