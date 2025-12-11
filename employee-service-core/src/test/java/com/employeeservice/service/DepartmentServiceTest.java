package com.employeeservice.service;

import com.employeeservice.dto.DepartmentCreateDto;
import com.employeeservice.entity.Department;
import com.employeeservice.entity.Employee;
import com.employeeservice.exception.ResourceNotFoundException;
import com.employeeservice.repository.DepartmentRepository;
import com.employeeservice.repository.EmployeeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class DepartmentServiceTest {
    @Autowired
    private KeycloakAdminClientService keycloakAdminClientService;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @BeforeEach
    void setup() {
        ObjectPostProcessor<Object> objectPostProcessor = new ObjectPostProcessor<>() {
            @Override
            public <O> O postProcess(O object) {
                return object;
            }
        };

        AuthenticationManagerBuilder authBuilder = new AuthenticationManagerBuilder(objectPostProcessor);

        Map<Class<?>, Object> sharedObjects = new HashMap<>();
        // Add shared objects if needed, e.g. ServletContext

        HttpSecurity httpSecurity = new HttpSecurity(objectPostProcessor, authBuilder, sharedObjects);
    }
    @AfterEach
    void tearDown() {
        employeeRepository.deleteAll();
        departmentRepository.deleteAll();
    }

    @Test
    void createDepartment_shouldSaveDepartment_whenDepartmentNameIsUnique() {
        // Arrange
        Department department = new Department();
        department.setName("Engineering");

        // Act
        Department savedDepartment = departmentService.createDepartment(department);

        // Assert
        assertThat(savedDepartment).isNotNull();
        assertThat(savedDepartment.getId()).isNotNull();
        assertThat(savedDepartment.getName()).isEqualTo("Engineering");

        // Verify DB state
        assertThat(departmentRepository.findByName("Engineering")).isPresent();
    }

    @Test
    void createDepartment_shouldThrowException_whenDepartmentNameAlreadyExists() {
        // Arrange
        Department department = new Department();
        department.setName("Engineering");
        departmentRepository.save(department);

        Department duplicate = new Department();
        duplicate.setName("Engineering");

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            departmentService.createDepartment(duplicate);
        });

        assertThat(exception.getMessage()).isEqualTo("Department with name Engineering already exists!");
    }

    @Test
    void getDepartmentById_ShouldReturnDepartment_whenDepartmentIdIsUnique() {
        // Arrange
        Department department = new Department();
        department.setName("Engineering");
        Department saved = departmentRepository.save(department);

        // Act
        Department result = departmentService.getDepartmentById(saved.getId());

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(saved.getId());
        assertThat(result.getName()).isEqualTo("Engineering");
    }

    @Test
    void getDepartmentById_ShouldThrowException_whenDepartmentDoesNotExist() {
        UUID randomId = UUID.randomUUID();

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            departmentService.getDepartmentById(randomId);
        });

        assertThat(exception.getMessage()).isEqualTo("Department with id "+ randomId +" not found!");
    }
    
    // Update Test
    @Test
    void updateDepartment_ShouldUpdateDepartment_whenDepartmentExists() {
        //Given 
        Department department = new Department();
        department.setName("Engineering");
        Department saved = departmentRepository.save(department);

        DepartmentCreateDto dto = new DepartmentCreateDto("HR");
        
        //When 
        Department updated = departmentService.updateDepartment(saved.getId(), dto);
        
        //Assert 
        assertThat(updated.getName()).isEqualTo("HR");
        assertThat(departmentRepository.findById(saved.getId()))
                .isPresent()
                .get()
                .extracting(Department::getName)
                .isEqualTo("HR");
    }

    @Test
    void updateDepartment_ShouldThrowException_whenDepartmentDoesNotExist() {
        UUID randomId = UUID.randomUUID();
        DepartmentCreateDto dto = new DepartmentCreateDto("HR");

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            departmentService.updateDepartment(randomId, dto);
        });

        assertThat(exception.getMessage()).isEqualTo("Department with id "+ randomId +" not found!");
    }
    // Delete
    @Test
    void deleteDepartment_ShouldDeleteDepartment_whenNoEmployeesAssigned() {
        Department department = new Department();
        department.setName("To Delete Department");
        Department saved = departmentRepository.save(department);

        // when
        departmentService.deleteDepartment(saved.getId());

        // Assert
        assertThat(departmentRepository.findById(saved.getId())).isEmpty();

    }
    @Test
    void deleteDepartment_ShouldThrowException_whenDepartmentDoesNotExist() {
        UUID randomId = UUID.randomUUID();

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            departmentService.deleteDepartment(randomId);
        });

        assertThat(exception.getMessage()).isEqualTo("Department with id "+ randomId +" not found!");
    }

    @Test
    void deleteDepartment_ShouldThrowException_whenNoEmployeeAssigned() {
        Department department = new Department();
        department.setName("With Employee");
        Department saved = departmentRepository.save(department);

        Employee emp = new Employee();
        emp.setFirstName("Joe");
        emp.setLastName("Smith");
        emp.setDepartment(saved);
        employeeRepository.save(emp);

        assertThrows(IllegalStateException.class, () -> {
            departmentService.deleteDepartment(saved.getId());
        });

        assertThat(departmentRepository.findById(saved.getId())).isPresent();
    }

// Get DepartmetnBy name
@Test
void getDepartmentByName_ShouldReturnDepartment_whenNameExists() {
    Department dept = new Department();
    dept.setName("Marketing");
    departmentRepository.save(dept);

    Department found = departmentService.getDepartmentByName("Marketing");

    assertThat(found).isNotNull();
    assertThat(found.getName()).isEqualTo("Marketing");
}

    @Test
    void getDepartmentByName_ShouldThrowException_whenNameNotFound() {
        assertThrows(ResourceNotFoundException.class,
                () -> departmentService.getDepartmentByName("NonExistent"));
    }

}
