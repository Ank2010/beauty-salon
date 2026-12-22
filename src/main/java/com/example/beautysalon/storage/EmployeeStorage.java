package com.example.beautysalon.storage;

import com.example.beautysalon.model.Employee;
import java.util.List;

public interface EmployeeStorage {

    void addEmployee(Employee employee);

    Employee findEmployeeByNumber(Integer number);

    boolean removeEmployee(Integer number);

    List<Employee> getAllEmployees();
}
