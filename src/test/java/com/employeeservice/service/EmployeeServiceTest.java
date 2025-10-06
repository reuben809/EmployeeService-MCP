package com.employeeservice.service;

import com.employeeservice.entity.Department;
import com.employeeservice.entity.Employee;
import com.employeeservice.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentService departmentService;

    @Mock
    private KeycloakAdminClientService keycloakAdminClientService;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee;
    private Department department;

    @BeforeEach
    public void setup() {
        department = new Department();
        department.setId(UUID.randomUUID());
        department.setName("Department 1");

        employee = new Employee();
        employee.setId(UUID.randomUUID());
        employee.setFirstName("First Name");
        employee.setLastName("Last Name");
        employee.setEmail("Email@email.com");

    }

    @Test
    @DisplayName("getEmployeeById should return employee when found")
    void whenGetEmployeeById_andEmployeeExists_thenReturnEmployee(){
        when(employeeRepository.findById(employee.getId())).thenReturn(Optional.of(employee));

        Employee foundEmployee = employeeService.getEmployeeById(employee.getId());

        assertThat(foundEmployee).isNotNull();
        assertThat(foundEmployee.getFirstName()).isEqualTo("First Name");
        assertThat(foundEmployee.getLastName()).isEqualTo("Last Name");
    }

    @Test
    @DisplayName("getEmployeeById should throw exception when not found")
    void whenGetEmployeeById_andEmployeeDoesNotExist_thenThrowException(){
        when(employeeRepository.findById(employee.getId())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> employeeService.getEmployeeById(UUID.randomUUID()));
    }


    @Test
    @DisplayName("assignEmployeeToDepartment should successfully assign department")
    void whenAssignEmployeeToDepartment_thenSuccess() {
        // Arrange
        when(employeeRepository.findById(employee.getId())).thenReturn(Optional.of(employee));

        when(departmentService.getDepartmentById(department.getId())).thenReturn(department);

        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        //Act

        Employee updatedEmployee = employeeService.assignEmployeeToDepartment(employee.getId(), department.getId());

        // Assert

        assertThat(updatedEmployee).isNotNull();
        assertThat(updatedEmployee.getFirstName()).isEqualTo("First Name");
        assertThat(updatedEmployee.getDepartment()).isEqualTo(department);

        verify(employeeRepository, times(1)).save(employee);

    }

    @Test
    @DisplayName("deleteEmployee should call repository and Keycloak service")
    void whenDeleteEmployee_thenCallsRepositoryAndKeycloak() {
        // Arrange
        when(employeeRepository.findById(employee.getId())).thenReturn(Optional.of(employee));

        doNothing().when(keycloakAdminClientService).deleteKeycloakUser(employee.getEmail());
        doNothing().when(employeeRepository).deleteById(employee.getId());

        //Act
        employeeService.deleteEmployee(employee.getId());

        // assert
        verify(keycloakAdminClientService, times(1)).deleteKeycloakUser(employee.getEmail());
        verify(employeeRepository, times(1)).deleteById(employee.getId());
    }

    @Test
    @DisplayName("deleteEmployee should still delete from DB even if Keycloak fails")
    void whenDeleteEmployee_andKeycloakFails_thenStillDeletesFromDb() {
        // Arrange
        when(employeeRepository.findById(employee.getId())).thenReturn(Optional.of(employee));
        // Simulate Keycloak throwing an error.
        doThrow(new RuntimeException("Keycloak API down"))
                .when(keycloakAdminClientService)
                .deleteKeycloakUser(employee.getEmail());

        // Act
        employeeService.deleteEmployee(employee.getId());

        // Assert
        // We verify that even with the Keycloak exception, the repository's deleteById method was still called.
        // This confirms the behavior of your try-catch block.
        verify(employeeRepository, times(1)).deleteById(employee.getId());
    }

}