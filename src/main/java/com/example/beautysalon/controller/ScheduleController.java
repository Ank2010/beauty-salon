package com.example.beautysalon.controller;

import com.example.beautysalon.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.example.beautysalon.exception.InvalidDataException;
import com.example.beautysalon.exception.ResourceNotFoundException;

import com.example.beautysalon.dto.ScheduleDto;
import com.example.beautysalon.service.ScheduleService;
import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/schedules")
public class ScheduleController {
    private final ScheduleService service;
    private final EmployeeRepository employees;
    public ScheduleController(ScheduleService service, EmployeeRepository employees) {
        this.service = service;
        this.employees = employees;
    }
    private ScheduleDto toDto(com.example.beautysalon.model.Schedule e) {
        return new ScheduleDto(e.getWorkplaceId(), e.getWorkDate(), e.getStartTime(), e.getEndTime(), e.getEmployee().getEmployeeNumber());
    }
    @GetMapping
    public List<ScheduleDto> findAll() {
        return service.findAll().stream().map(this::toDto).toList();
    }
    @GetMapping("/find")
    public ScheduleDto findById(@RequestParam Integer workplaceId, @RequestParam java.time.LocalDate workDate, @RequestParam java.time.LocalTime startTime) {
        return toDto(service.findById(new ScheduleKey(workplaceId, workDate, startTime)));
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScheduleDto create(@RequestBody ScheduleDto d) {
        return toDto(service.create(new Schedule(d.workplaceId(), d.workDate(), d.startTime(), d.endTime(), employee(d.employeeNumber()))));
    }
    @PutMapping("")
    public ScheduleDto update(@RequestParam Integer workplaceId, @RequestParam java.time.LocalDate workDate, @RequestParam java.time.LocalTime startTime, @RequestBody ScheduleDto d) {
        return toDto(service.update(new ScheduleKey(workplaceId, workDate, startTime), new Schedule(workplaceId, workDate, startTime, d.endTime(), employee(d.employeeNumber()))));
    }
    @DeleteMapping("")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestParam Integer workplaceId, @RequestParam java.time.LocalDate workDate, @RequestParam java.time.LocalTime startTime) {
        service.delete(new ScheduleKey(workplaceId, workDate, startTime));
    }
    private Employee employee(Integer id) {

        if (id == null) {
            throw new InvalidDataException(
                    "Табельный номер сотрудника обязателен"
            );
        }

        return employees.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Сотрудник с табельным номером "
                                + id + " не найден"
                ));
    }

    @GetMapping("/my")
    public List<ScheduleDto> findMy(
            @AuthenticationPrincipal CustomUserDetails user) {

        return service.findByEmployee(user.getEmployeeId())
                .stream()
                .map(this::toDto)
                .toList();
    }
}
