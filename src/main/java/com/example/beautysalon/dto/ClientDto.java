package com.example.beautysalon.dto;
import java.time.LocalDate;

public record ClientDto(String phone, String firstName, String lastName, String patronymic, String email, LocalDate registrationDate) {}
