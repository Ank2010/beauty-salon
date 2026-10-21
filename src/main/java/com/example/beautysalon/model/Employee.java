
package com.example.beautysalon.model;

import java.time.LocalDate;

public class Employee extends User {

    public enum EmployeeStatus {
        WORKING,
        ON_SICK_LEAVE,
        ON_VACATION,
        DISMISSED
    }

    private Long employeeNumber;
    private String specialization;
    private LocalDate hireDate;
    private EmployeeStatus status;

    public Employee(Long employeeNumber, String name,
                    String phone, String specialization,
                    LocalDate hireDate) {

        super(name, phone, UserRole.EMPLOYEE);

        this.employeeNumber = employeeNumber;
        this.specialization = specialization;
        this.hireDate = hireDate;
        this.status = EmployeeStatus.WORKING;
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

    public EmployeeStatus getStatus() {
        return status;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public void setHireDate(LocalDate hireDate) {
        this.hireDate = hireDate;
    }

    public void setStatus(EmployeeStatus status) {
        if (status == null) {
            throw new IllegalArgumentException(
                    "Статус сотрудника не может быть null"
            );
        }

        this.status = status;
    }

    @Override
    public String toString() {
        return super.toString() +
                ", employeeNumber=" + employeeNumber +
                ", specialization='" + specialization + '\'' +
                ", hireDate=" + hireDate +
                ", status=" + status;
    }
}
