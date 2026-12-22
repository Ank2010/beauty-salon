package com.example.beautysalon.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record AvailableSlotDto(
        Integer workplaceId,
        Integer employeeNumber,
        String employeeName,
        LocalDate workDate,
        LocalTime shiftStartTime,
        LocalTime startTime,
        LocalTime endTime
) {
}