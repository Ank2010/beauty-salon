package com.example.beautysalon.storage;

import com.example.beautysalon.model.Employee;
import java.util.List;

public interface EmployeeStorage {

    void addEmployee(Employee employee);

    Employee findEmployeeByNumber(Long number);

    boolean removeEmployee(Long number);

    List<Employee> getAllEmployees();
}
