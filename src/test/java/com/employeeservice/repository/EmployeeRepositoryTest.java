package com.employeeservice.repository;


import com.employeeservice.entity.Department;
import com.employeeservice.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;


//@DataJpaTest
class EmployeeRepositoryTest {

//    @Autowired
    private TestEntityManager entityManager;
//
//    @Autowired
    private EmployeeRepository employeeRepository;

    private Department savedDepartment;

    @Autowired
    private DepartmentRepository departmentRepository;


    @BeforeEach
    void setUp() {
        Department engineering  = new Department();
        engineering.setName("Engineering");
//        savedDepartment = entityManager.persist(engineering);
        departmentRepository.save(engineering);
    }

    @Test
    public void whenExistsByDepartmentId_withExistingEmployee_thenReturnTrue(){
        // Arrange

        Employee employee = new Employee();
        employee.setFirstName("Test");
        employee.setLastName("User");
        employee.setEmail("eg@gmail.com");
        employee.setDepartment(savedDepartment);
        entityManager.persist(employee);
        entityManager.flush();

        // Act
        boolean exists = employeeRepository.existsByDepartmentId(savedDepartment.getId());

        // Assert

        assertThat(exists).isEqualTo(true);

    }

    @Test
    public void whenExistsByDepartmentId_withoutEmployee_thenReturnFalse(){
        Department emptyDepartment = new Department();
        emptyDepartment.setName("Empty Department");
        entityManager.persist(emptyDepartment);
        entityManager.flush();

        boolean exists = employeeRepository.existsByDepartmentId(emptyDepartment.getId());

        assertThat(exists).isEqualTo(false);
    }

    @Test
    public void whenFindingByEmail_thenReturnEmployee(){
        //Arrange
        Employee david = new Employee();
        david.setFirstName("David");
        david.setLastName("User");
        david.setEmail("e@gmail.com");
        david.setDepartment(savedDepartment);
        entityManager.persist(david);
        entityManager.flush();

        //Act
        List<Employee> foundEmployee = employeeRepository.findByEmail(david.getEmail());

        //Assert
        assertThat(foundEmployee).isNotNull();
        assertThat(foundEmployee.get(0).getEmail()).isEqualTo("e@gmail.com");
        assertThat(foundEmployee.get(0).getLastName()).isEqualTo("User");
        assertThat(foundEmployee.get(0).getDepartment().getId()).isEqualTo(savedDepartment.getId());
        assertThat(foundEmployee.get(0).getFirstName()).isEqualTo("David");
    }

    @Test
    public void whenEmailDoesNotExist_thenReturnEmptyList() {
        List<Employee> result = employeeRepository.findByEmail("nonexistent@gmail.com");
        assertThat(result).isEmpty();
    }

    @Test
    public void whenEmailIsNull_thenReturnEmptyList() {
        List<Employee> result = employeeRepository.findByEmail(null);
        assertThat(result).isEmpty();
    }

    @Test
    public void whenEmailIsEmpty_thenReturnEmptyList() {
        List<Employee> result = employeeRepository.findByEmail("");
        assertThat(result).isEmpty();
    }

    @Test
    public void whenEmailIsWhitespace_thenReturnEmptyList() {
        List<Employee> result = employeeRepository.findByEmail("   ");
        assertThat(result).isEmpty();
    }

    @Test
    public void whenEmailCaseDiffers_thenReturnEmptyList() {
        Employee emp = new Employee();
        emp.setFirstName("Alice");
        emp.setLastName("Smith");
        emp.setEmail("alice@gmail.com");
        emp.setDepartment(savedDepartment);
        entityManager.persist(emp);
        entityManager.flush();

        List<Employee> result = employeeRepository.findByEmail("ALICE@GMAIL.COM");
        assertThat(result).isEmpty();
    }





}
