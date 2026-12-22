package com.example.beautysalon.model;

import java.time.LocalDate;

public class Employee extends User {

    private Long employeeNumber;
    private String specialization;
    private LocalDate hireDate;

    public Employee(Long employeeNumber, String name,
                    String phone, String specialization,
                    LocalDate hireDate) {

        super(name, phone, UserRole.EMPLOYEE);

        this.employeeNumber = employeeNumber;
        this.specialization = specialization;
        this.hireDate = hireDate;
    }

    public Long getEmployeeNumber() {
        return employeeNumber;
    }

    public String getSpecialization() {
        return specialization;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    @Override
    public String toString() {
        return super.toString() +
                ", employeeNumber=" + employeeNumber +
                ", specialization='" + specialization + '\'' +
                ", hireDate=" + hireDate;
    }
}
