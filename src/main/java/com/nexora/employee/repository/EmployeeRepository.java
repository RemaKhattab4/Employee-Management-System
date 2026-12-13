package com.nexora.employee.repository;

import com.nexora.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    long countByStatusIgnoreCase(String status);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    @Query(value = "SELECT * FROM employees WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<Employee> findByIdForUpdate(@Param("id") Long id);
    @Query("SELECT e.id AS employeeId, e.firstName AS firstName, e.lastName AS lastName FROM Employee e")
    List<EmployeeNameProjection> findAllEmployeeNames();

    interface EmployeeNameProjection {
        Long getEmployeeId();

        String getFirstName();

        String getLastName();
    }

    @Query("SELECT e.department.name, COUNT(e) " +
            "FROM Employee e " +
            "WHERE e.department IS NOT NULL " +
            "GROUP BY e.department.name")
    List<Object[]> countEmployeesByDepartment();
}
