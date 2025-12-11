package com.employeeservice.service;

import com.employeeservice.dto.EmployeePersonalUpdateDto;
import com.employeeservice.entity.Department;
import com.employeeservice.entity.Employee;
import com.employeeservice.repository.DepartmentRepository;
import com.employeeservice.repository.EmployeeRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class EmployeeServiceIT {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    @DisplayName("updatePersonalInfo should persist changes to the database")
    void whenUpdatePersonalInfo_thenEmployeeIsUpdated() {
        // Arrange
        Department department = new Department();
        department.setName("Department 1");
        departmentRepository.save(department);

        Employee employee = new Employee();
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("john.doe@gmail.com");
        employee.setDepartment(department);
        employeeRepository.save(employee);

        EmployeePersonalUpdateDto updateDto = new EmployeePersonalUpdateDto();
        updateDto.setFirstName("David");
        updateDto.setLastName("Blaine");
        updateDto.setEmail("changed.email@gmail.com");
        updateDto.setPhoneNumber("1234567890");

        // Act
        employeeService.updatePersonalInfo(employee.getId(), updateDto);

        // Assert
        Employee updatedEmployee = employeeRepository.findById(employee.getId()).orElseThrow();

        assertThat(updatedEmployee.getId()).isEqualTo(employee.getId());
        assertThat(updatedEmployee.getFirstName()).isEqualTo(updateDto.getFirstName());
        assertThat(updatedEmployee.getLastName()).isEqualTo(updateDto.getLastName());
        assertThat(updatedEmployee.getEmail()).isEqualTo(updateDto.getEmail());
        assertThat(updatedEmployee.getPhoneNumber()).isEqualTo(updateDto.getPhoneNumber());
    }

    @Test
    @DisplayName("delete employee should delete employee from the database")
    void whenDeleteEmployee_thenEmployeeIsDeleted() {
        Department department = new Department();
        department.setName("Department 1");
        departmentRepository.save(department);

        Employee employee = new Employee();
        employee.setFirstName("John");
        employee.setLastName("Doe");
        employee.setEmail("TESTMAIL@gmail.com");
        employee.setDepartment(department);
        employeeRepository.save(employee);

        // Act
        employeeService.deleteEmployee(employee.getId());

        // Assert
        boolean exists = employeeRepository.existsById(employee.getId());
        assertThat(exists).isFalse();
    }
}
