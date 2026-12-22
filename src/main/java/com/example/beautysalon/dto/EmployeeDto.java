package com.example.beautysalon.dto;
import java.time.LocalDate;
import com.example.beautysalon.model.EmployeeStatus;

public record EmployeeDto(Integer employeeNumber, String firstName, String lastName, String patronymic, String phone, String specialization, LocalDate hireDate, EmployeeStatus status) {}
