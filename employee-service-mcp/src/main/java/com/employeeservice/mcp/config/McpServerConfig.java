package com.employeeservice.mcp.config;

import com.employeeservice.mcp.tools.DepartmentTools;
import com.employeeservice.mcp.tools.EmployeeTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MCP Server Configuration - Registers tools with the MCP server.
 * 
 * This configuration uses Spring AI's MethodToolCallbackProvider to
 * automatically discover methods annotated with @Tool and expose them
 * via the Model Context Protocol (MCP).
 */
@Configuration
public class McpServerConfig {

    private static final Logger logger = LoggerFactory.getLogger(McpServerConfig.class);

    /**
     * Register Employee tools with MCP server.
     * Tools: create_employee, get_employee, list_employees, delete_employee,
     * update_employee_salary
     */
    @Bean
    public ToolCallbackProvider employeeToolsProvider(EmployeeTools employeeTools) {
        logger.info("Registering Employee MCP tools...");
        return MethodToolCallbackProvider.builder()
                .toolObjects(employeeTools)
                .build();
    }

    /**
     * Register Department tools with MCP server.
     * Tools: create_department, get_department, list_departments,
     * update_department, delete_department
     */
    @Bean
    public ToolCallbackProvider departmentToolsProvider(DepartmentTools departmentTools) {
        logger.info("Registering Department MCP tools...");
        return MethodToolCallbackProvider.builder()
                .toolObjects(departmentTools)
                .build();
    }
}
