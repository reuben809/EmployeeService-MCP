package com.employeeservice.controller;

import com.employeeservice.dto.*;
import com.employeeservice.entity.Department;
import com.employeeservice.entity.Employee;
import com.employeeservice.repository.DepartmentRepository;
import com.employeeservice.repository.EmployeeRepository;
import com.employeeservice.service.KeycloakAdminClientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EmployeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private KeycloakAdminClientService keycloakAdminClientService;

    private Department techDepartment;
    private Department salesDepartment;

    @BeforeEach
    void setUp() {
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();

        techDepartment = new Department();
        techDepartment.setName("Technology");
        departmentRepository.save(techDepartment);

        salesDepartment = new Department();
        salesDepartment.setName("Sales");
        departmentRepository.save(salesDepartment);
    }

    // --- CREATE Endpoints ---
    @Test
    @WithMockUser
    @Transactional
    void createEmployee_withValidData_shouldSucceed() throws Exception {
        EmployeeCreateDto createDto = new EmployeeCreateDto("Jane", "Doe", "jane.doe@example.com", new BigDecimal("90000"), techDepartment.getId());

        mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Jane")))
                .andExpect(jsonPath("$.lastName", is("Doe")))
                .andExpect(jsonPath("$.email", is(createDto.getEmail())));
        assertEquals(1, employeeRepository.count());
    }

    @Test
    @WithMockUser
    void bulkEmployees_shouldCreateAllEmployees() throws Exception {
        List<EmployeeCreateDto> createDtos = List.of(
                new EmployeeCreateDto("Clark", "Kent", "clark.k@example.com", new BigDecimal("75000"), techDepartment.getId()),
                new EmployeeCreateDto("Lois", "Lane", "lois.l@example.com", new BigDecimal("72000"), salesDepartment.getId())
        );

        mockMvc.perform(post("/api/v1/employees/bulk")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDtos)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$", hasSize(2)));

        assertEquals(2, employeeRepository.count());
    }

    // --- GET Endpoints ---
    @Test
    @WithMockUser
    void getAllEmployees_shouldReturnAllEmployees() throws Exception {
        // ✅ CORRECTED: Use setters to create entities
        Employee emp1 = new Employee();
        emp1.setFirstName("John");
        emp1.setLastName("Doe");
        emp1.setEmail("john.d@example.com");
        emp1.setSalary(new BigDecimal("80000"));
        emp1.setDepartment(techDepartment);
        employeeRepository.save(emp1);

        Employee emp2 = new Employee();
        emp2.setFirstName("Mary");
        emp2.setLastName("Jane");
        emp2.setEmail("mary.j@example.com");
        emp2.setSalary(new BigDecimal("82000"));
        emp2.setDepartment(salesDepartment);
        employeeRepository.save(emp2);

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @WithMockUser
    void getEmployeeById_whenExists_shouldReturnEmployee() throws Exception {
        // ✅ CORRECTED: Use setters to create entities
        Employee employee = new Employee();
        employee.setFirstName("Peter");
        employee.setLastName("Parker");
        employee.setEmail("peter.p@example.com");
        employee.setSalary(new BigDecimal("60000"));
        employee.setDepartment(techDepartment);
        Employee saved = employeeRepository.save(employee);

        mockMvc.perform(get("/api/v1/employees/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Peter")));
    }

    @Test
    @WithMockUser
    void getEmployeeByEmail_whenExists_shouldReturnEmployee() throws Exception {
        // ✅ CORRECTED: Use setters to create entities
        Employee employee = new Employee();
        employee.setFirstName("Bruce");
        employee.setLastName("Wayne");
        employee.setEmail("bruce.w@example.com");
        employee.setSalary(new BigDecimal("200000"));
        employee.setDepartment(techDepartment);
        Employee saved = employeeRepository.save(employee);

        mockMvc.perform(get("/api/v1/employees/email/{email}", saved.getEmail()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName", is("Wayne")));
    }

    // --- UPDATE Endpoints ---
    @Test
    @WithMockUser
    void updatePersonalInfo_shouldUpdateEmployeeDetails() throws Exception {
        // ✅ CORRECTED: Use setters to create entities
        Employee employee = new Employee();
        employee.setFirstName("Tony");
        employee.setLastName("Stark");
        employee.setEmail("tony.s@example.com");
        employee.setSalary(new BigDecimal("1000000"));
        employee.setDepartment(techDepartment);
        Employee saved = employeeRepository.save(employee);

        EmployeePersonalUpdateDto updateDto = new EmployeePersonalUpdateDto("Anthony", "Stark", "ironman@example.com");

        mockMvc.perform(put("/api/v1/employees/{id}/personal-info", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Anthony")))
                .andExpect(jsonPath("$.email", is("ironman@example.com")));

        Employee updated = employeeRepository.findById(saved.getId()).orElseThrow();
        assertEquals("Anthony", updated.getFirstName());
    }

    @Test
    @WithMockUser
    void updateEmployeeSalary_shouldUpdateSalary() throws Exception {
        // ✅ CORRECTED: Use setters to create entities
        Employee employee = new Employee();
        employee.setFirstName("Steve");
        employee.setLastName("Rogers");
        employee.setEmail("steve.r@example.com");
        employee.setSalary(new BigDecimal("95000"));
        employee.setDepartment(techDepartment);
        Employee saved = employeeRepository.save(employee);

        EmployeeSalaryUpdateDto updateDto = new EmployeeSalaryUpdateDto(new BigDecimal("110000.0"));

        mockMvc.perform(put("/api/v1/employees/{id}/salary", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salary", is(110000.0)));
    }

    @Test
    @WithMockUser
    void assignDepartment_shouldChangeEmployeeDepartment() throws Exception {
        // ✅ CORRECTED: Use setters to create entities
        Employee employee = new Employee();
        employee.setFirstName("Wanda");
        employee.setLastName("Maximoff");
        employee.setEmail("wanda.m@example.com");
        employee.setSalary(new BigDecimal("120000"));
        employee.setDepartment(techDepartment);
        Employee saved = employeeRepository.save(employee);

        mockMvc.perform(put("/api/v1/employees/{employeeId}/department/{departmentId}", saved.getId(), salesDepartment.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department.name", is("Sales")));
    }

    // --- DELETE Endpoint ---
    @Test
    @WithMockUser
    void deleteEmployee_shouldRemoveEmployee() throws Exception {
        // ✅ CORRECTED: Use setters to create entities
        Employee employee = new Employee();
        employee.setFirstName("Natasha");
        employee.setLastName("Romanoff");
        employee.setEmail("nat.r@example.com");
        employee.setSalary(new BigDecimal("150000"));
        employee.setDepartment(techDepartment);
        Employee saved = employeeRepository.save(employee);

        assertTrue(employeeRepository.existsById(saved.getId()));

        mockMvc.perform(delete("/api/v1/employees/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        assertFalse(employeeRepository.existsById(saved.getId()));
    }

    // --- SEARCH Endpoints ---
    @Test
    @WithMockUser
    void searchEmployee_byDepartment_shouldReturnMatchingEmployees() throws Exception {
        // ✅ CORRECTED: Use setters to create entities
        Employee emp1 = new Employee();
        emp1.setFirstName("Clint");
        emp1.setLastName("Barton");
        emp1.setEmail("clint.b@example.com");
        emp1.setSalary(new BigDecimal("90000"));
        emp1.setDepartment(techDepartment);
        employeeRepository.save(emp1);

        Employee emp2 = new Employee();
        emp2.setFirstName("Pepper");
        emp2.setLastName("Potts");
        emp2.setEmail("pepper.p@example.com");
        emp2.setSalary(new BigDecimal("180000"));
        emp2.setDepartment(salesDepartment);
        employeeRepository.save(emp2);

        mockMvc.perform(get("/api/v1/employees/search")
                        .param("departmentId", techDepartment.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName", is("Clint")));
    }

    @Test
    @WithMockUser
    void getEmployeesBySalaryRange_shouldReturnMatchingEmployees() throws Exception {
        // ✅ CORRECTED: Use setters to create entities
        Employee emp1 = new Employee();
        emp1.setFirstName("Happy");
        emp1.setLastName("Hogan");
        emp1.setEmail("happy.h@example.com");
        emp1.setSalary(new BigDecimal("50000"));
        employeeRepository.save(emp1);

        Employee emp2 = new Employee();
        emp2.setFirstName("Bucky");
        emp2.setLastName("Barnes");
        emp2.setEmail("bucky.b@example.com");
        emp2.setSalary(new BigDecimal("100000"));
        employeeRepository.save(emp2);

        Employee emp3 = new Employee();
        emp3.setFirstName("Sam");
        emp3.setLastName("Wilson");
        emp3.setEmail("sam.w@example.com");
        emp3.setSalary(new BigDecimal("150000"));
        employeeRepository.save(emp3);

        mockMvc.perform(get("/api/v1/employees/salary-range")
                        .param("minSalary", "80000")
                        .param("maxSalary", "120000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName", is("Bucky")));
    }

    @Test
    @WithMockUser
    void searchEmployeesComplex_shouldReturnMatchingEmployees() throws Exception {
        // ✅ CORRECTED: Use setters to create entities
        Employee emp1 = new Employee();
        emp1.setFirstName("Thor");
        emp1.setLastName("Odinson");
        emp1.setEmail("thor.o@example.com");
        emp1.setSalary(new BigDecimal("500000"));
        emp1.setDepartment(techDepartment);
        employeeRepository.save(emp1);

        Employee emp2 = new Employee();
        emp2.setFirstName("Loki");
        emp2.setLastName("Odinson");
        emp2.setEmail("loki.o@example.com");
        emp2.setSalary(new BigDecimal("400000"));
        emp2.setDepartment(salesDepartment);
        employeeRepository.save(emp2);

        // ✅ CORRECTED: Use setDepartmentName as per your DTO
        EmployeeSearchCriteria criteria = new EmployeeSearchCriteria();
        criteria.setLastName("Odinson");
        criteria.setDepartmentName("Technology");

        mockMvc.perform(post("/api/v1/employees/search/complex")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(criteria)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName", is("Thor")));
    }
}