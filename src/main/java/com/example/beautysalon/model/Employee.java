
package com.example.beautysalon.model;

import com.example.beautysalon.exception.InvalidDataException;
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.time.LocalDate;

import jakarta.persistence.Convert;
import org.hibernate.annotations.ColumnTransformer;

@Entity
@Table(name = "employees")
public class Employee extends User {

    @Id
    @Column(name = "employee_id")
    private Integer employeeNumber;

    @Column(name = "specialization", nullable = false, length = 50)
    private String specialization;

    @Column(name = "hire_date", nullable = false)
    private LocalDate hireDate;

    @Convert(converter = EmployeeStatusConverter.class)
    @Column(name = "status", nullable = false, columnDefinition = "employee_status")
    @ColumnTransformer(write = "?::employee_status")
    private EmployeeStatus status;

    protected Employee() {
        super();
    }

    public Employee(Integer employeeNumber, String firstName,
                    String lastName, String patronymic,
                    String phone, String specialization,
                    LocalDate hireDate, EmployeeStatus status) {

        super(firstName, lastName, patronymic,
                phone, UserRole.EMPLOYEE);

        if (employeeNumber == null || employeeNumber <= 0) {
            throw new InvalidDataException(
                    "Табельный номер должен быть положительным"
            );
        }

        this.employeeNumber = employeeNumber;
        setSpecialization(specialization);
        setHireDate(hireDate);
        setStatus(status);
    }

    @Override
    @Access(AccessType.PROPERTY)
    @Column(name = "phone", nullable = false,
            unique = true, length = 12)
    public String getPhone() {
        return super.getPhone();
    }

    @Override
    public void setPhone(String phone) {
        super.setPhone(phone);
    }

    @Override
    public UserRole getRole() {
        return UserRole.EMPLOYEE;
    }

    public Integer getEmployeeNumber() {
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
        if (specialization == null || specialization.isBlank()) {
            throw new InvalidDataException(
                    "Специализация обязательна"
            );
        }

        if (specialization.trim().length() > 50) {
            throw new InvalidDataException(
                    "Специализация не должна превышать 50 символов"
            );
        }

        this.specialization = specialization.trim();
    }

    public void setHireDate(LocalDate hireDate) {
        if (hireDate == null) {
            throw new InvalidDataException(
                    "Дата приёма на работу обязательна"
            );
        }

        this.hireDate = hireDate;
    }

    public void setStatus(EmployeeStatus status) {
        if (status == null) {
            throw new InvalidDataException(
                    "Статус сотрудника обязателен"
            );
        }

        this.status = status;
    }
}
