package com.example.beautysalon.dto;
import java.time.LocalDate;
import java.time.LocalTime;

public record ScheduleDto(Integer workplaceId, LocalDate workDate, LocalTime startTime, LocalTime endTime, Integer employeeNumber) {}
