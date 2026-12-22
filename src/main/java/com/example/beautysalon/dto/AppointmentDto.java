package com.example.beautysalon.dto;
import java.time.LocalDate;
import java.time.LocalTime;
import com.example.beautysalon.model.AppointmentStatus;

public record AppointmentDto(Integer id, LocalDate appointmentDate, LocalTime appointmentTime, String comment, AppointmentStatus status, String clientPhone, String serviceName, Integer workplaceId, LocalTime shiftStartTime) {}
