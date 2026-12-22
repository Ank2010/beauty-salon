package com.example.beautysalon.service;

import lombok.extern.slf4j.Slf4j;
import com.example.beautysalon.dto.AvailableSlotDto;
import com.example.beautysalon.exception.ResourceNotFoundException;
import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class AvailabilityService {

    private final ScheduleRepository schedules;
    private final AppointmentRepository appointments;
    private final ServiceRepository services;

    public List<AvailableSlotDto> findAvailable(
            String serviceName,
            LocalDate date,
            String clientPhone) {

        var selectedService = services.findById(serviceName)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Услуга не найдена"
                        ));

        List<AvailableSlotDto> result = new ArrayList<>();

        List<Schedule> shifts =
                schedules.findByKeyWorkDate(date);

        List<Appointment> existing =
                appointments.findByAppointmentDate(date);

        for (Schedule shift : shifts) {

            Employee employee = shift.getEmployee();

            if (!employee.getSpecialization()
                    .equalsIgnoreCase(
                            selectedService.getCategory())) {
                continue;
            }

            LocalDateTime start = LocalDateTime.of(
                    date, shift.getStartTime());

            LocalDateTime shiftEnd = LocalDateTime.of(
                    date, shift.getEndTime());

            while (!start.plusMinutes(
                            selectedService.getDuration())
                    .isAfter(shiftEnd)) {

                LocalDateTime end = start.plusMinutes(
                        selectedService.getDuration());

                boolean occupied = false;

                for (Appointment appointment : existing) {

                    if (appointment.getStatus()
                            == AppointmentStatus.CANCELLED) {
                        continue;
                    }

                    boolean sameEmployee =
                            employee.getEmployeeNumber()
                                    .equals(appointment
                                            .getEmployee()
                                            .getEmployeeNumber());

                    boolean sameClient =
                            clientPhone != null &&
                                    clientPhone.equals(appointment
                                            .getClient().getPhone());

                    LocalDateTime existingStart =
                            LocalDateTime.of(
                                    date,
                                    appointment.getAppointmentTime()
                            );

                    LocalDateTime existingEnd =
                            existingStart.plusMinutes(
                                    appointment.getService()
                                            .getDuration()
                            );

                    if ((sameEmployee || sameClient)
                            && start.isBefore(existingEnd)
                            && end.isAfter(existingStart)) {

                        occupied = true;
                        break;
                    }
                }

                if (!occupied &&
                        start.isAfter(LocalDateTime.now())) {

                    result.add(new AvailableSlotDto(
                            shift.getWorkplaceId(),
                            employee.getEmployeeNumber(),
                            employee.getFirstName() + " "
                                    + employee.getLastName(),
                            date,
                            shift.getStartTime(),
                            start.toLocalTime(),
                            end.toLocalTime()
                    ));
                }

                start = start.plusMinutes(30);
            }
        }

        log.debug("Поиск свободных окон: дата={}, найдено={}", date, result.size());
        return result;
    }
}