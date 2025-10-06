package com.employeeservice.repository;

import com.employeeservice.dto.EmployeeSearchCriteria;
import com.employeeservice.entity.Department;
import com.employeeservice.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    private Department savedDepartment;
    private Department department2;
    private Employee employee1;
    private Employee employee2;

    @BeforeEach
    void setUp() {
        savedDepartment = new Department();
        savedDepartment.setName("Engineering");
        savedDepartment = departmentRepository.save(savedDepartment);

        department2 = new Department();
        department2.setName("Human Resources");
        department2 = departmentRepository.save(department2);

        employee1 = new Employee();
        employee1.setFirstName("Jane");
        employee1.setLastName("Doe");
        employee1.setEmail("jane.doe@example.com");
        employee1.setSalary(new BigDecimal("80000.00"));
        employee1.setCity("New York");
        employee1.setDepartment(savedDepartment);
        employeeRepository.save(employee1);

        employee2 = new Employee();
        employee2.setFirstName("John");
        employee2.setLastName("Smith");
        employee2.setEmail("john.smith@example.com");
        employee2.setSalary(new BigDecimal("120000.00"));
        employee2.setCity("Chicago");
        employee2.setDepartment(savedDepartment);
        employeeRepository.save(employee2);
    }


    @Test
    void whenExistsByDepartmentId_withExistingEmployee_thenReturnTrue() {
        boolean exists = employeeRepository.existsByDepartmentId(savedDepartment.getId());
        assertThat(exists).isTrue();
    }

    @Test
    void whenExistsByDepartmentId_withoutEmployee_thenReturnFalse() {
        Department emptyDepartment = new Department();
        emptyDepartment.setName("Empty Department");
        emptyDepartment = departmentRepository.save(emptyDepartment);

        boolean exists = employeeRepository.existsByDepartmentId(emptyDepartment.getId());

        assertThat(exists).isFalse();
    }

    @Test
    void whenFindingByEmail_thenReturnEmployee() {
        Employee david = new Employee();
        david.setFirstName("David");
        david.setLastName("User");
        david.setEmail("e@gmail.com");
        david.setDepartment(savedDepartment);
        employeeRepository.save(david);

        List<Employee> foundEmployee = employeeRepository.findByEmail("e@gmail.com");

        assertThat(foundEmployee).isNotEmpty();
        assertThat(foundEmployee.get(0).getFirstName()).isEqualTo("David");
        assertThat(foundEmployee.get(0).getDepartment().getId()).isEqualTo(savedDepartment.getId());
    }

    @Test
    void whenEmailDoesNotExist_thenReturnEmptyList() {
        assertThat(employeeRepository.findByEmail("nonexistent@gmail.com")).isEmpty();
    }

    @Test
    void whenEmailIsNull_thenReturnEmptyList() {
        assertThat(employeeRepository.findByEmail(null)).isEmpty();
    }

    @Test
    void whenEmailIsEmpty_thenReturnEmptyList() {
        assertThat(employeeRepository.findByEmail("")).isEmpty();
    }

    @Test
    void whenEmailIsWhitespace_thenReturnEmptyList() {
        assertThat(employeeRepository.findByEmail("   ")).isEmpty();
    }

    @Test
    void whenEmailCaseDiffers_thenReturnEmptyList() {
        Employee emp = new Employee();
        emp.setFirstName("Alice");
        emp.setLastName("Smith");
        emp.setEmail("alice@gmail.com");
        emp.setDepartment(savedDepartment);
        employeeRepository.save(emp);

        // Case sensitive → should return empty
        List<Employee> result = employeeRepository.findByEmail("ALICE@GMAIL.COM");
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("findComplex should build query with salary lessThan predicate")
    void whenTryingComplexSearch_thenReturnEmployee() {
        Employee david = new Employee();
        david.setFirstName("David");
        david.setLastName("User");
        david.setEmail("bleh.bleh@gmail.com");
        david.setCity("Japan");
        david.setState("CA");
        david.setCountry("USA");
        david.setSalary(new BigDecimal("15000.00"));
        david.setDepartment(savedDepartment);
        employeeRepository.save(david);

        EmployeeSearchCriteria criteria = new EmployeeSearchCriteria();
        criteria.setFirstName(david.getFirstName());
        criteria.setLastName(david.getLastName());
        criteria.setEmail(david.getEmail());
        criteria.setDepartmentName(savedDepartment.getName());
        criteria.setCity(david.getCity());
        criteria.setState(david.getState());
        criteria.setCountry(david.getCountry());
        criteria.setSalaryTo(new BigDecimal(20000));

        List<Employee> result = employeeRepository.findComplex(criteria);

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getFirstName()).isEqualTo("David");
        assertThat(result.get(0).getDepartment().getId()).isEqualTo(savedDepartment.getId());
        assertThat(result.get(0).getLastName()).isEqualTo("User");
        assertThat(result.get(0).getCity()).isEqualTo("Japan");
        assertThat(result.get(0).getState()).isEqualTo("CA");
        assertThat(result.get(0).getCountry()).isEqualTo("USA");
        assertThat(result.get(0).getSalary()).isEqualByComparingTo(new BigDecimal("15000.00"));
    }

    @Test
    @DisplayName("when using findComples should NOT return employees with salary greater than salary to " )
    void whenSalaryGreaterThanSalaryTo_thenReturnEmptyList(){
        Employee prajwal = new Employee();
        prajwal.setFirstName("Prajwal");
        prajwal.setLastName("B M");
        prajwal.setEmail("praj@gmail.com");
        prajwal.setSalary(new BigDecimal("120000.00"));
        prajwal.setDepartment(department2);
        employeeRepository.save(prajwal);

        EmployeeSearchCriteria criteria = new EmployeeSearchCriteria();
        criteria.setFirstName(prajwal.getFirstName());
        criteria.setLastName(prajwal.getLastName());
        criteria.setEmail(prajwal.getEmail());
        criteria.setSalaryTo(new BigDecimal("12000.00"));

        List<Employee> result = employeeRepository.findComplex(criteria);

        assertThat(result).isEmpty();

    }

    @Test
    @DisplayName("findComplex should NOT return employees with salary less than salaryFrom")
    void whenSalaryLessThanSalaryFrom_thenReturnEmptyList(){
        Employee prajwal = new Employee();
        prajwal.setFirstName("Prajwal");
        prajwal.setLastName("B M");
        prajwal.setEmail("praj@gmail.com");
        prajwal.setSalary(new BigDecimal("120000.00"));
        prajwal.setDepartment(department2);
        employeeRepository.save(prajwal);

        EmployeeSearchCriteria criteria = new EmployeeSearchCriteria();
        criteria.setFirstName(prajwal.getFirstName());
        criteria.setLastName(prajwal.getLastName());
        criteria.setEmail(prajwal.getEmail());
        criteria.setSalaryFrom(new BigDecimal("1200000.00"));

        List<Employee> result = employeeRepository.findComplex(criteria);

        assertThat(result).isEmpty();
    }


}
