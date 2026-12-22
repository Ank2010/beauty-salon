package com.example.beautysalon.repository;

import com.example.beautysalon.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository
        extends JpaRepository<Employee, Integer>,
        JpaSpecificationExecutor<Employee> {

    @Query(value = "select * from employees where status::text = cast(:status as text)", nativeQuery = true)
    List<Employee> findByStatusValue(@Param("status") String status);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndEmployeeNumberNot(
            String phone, Integer employeeNumber);
}
