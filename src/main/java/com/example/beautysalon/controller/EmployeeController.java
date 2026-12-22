package com.example.beautysalon.controller;

import com.example.beautysalon.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.example.beautysalon.dto.EmployeeDto;
import com.example.beautysalon.model.Employee;
import com.example.beautysalon.model.EmployeeStatus;
import com.example.beautysalon.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    private EmployeeDto toDto(Employee e) {
        return new EmployeeDto(e.getEmployeeNumber(), e.getFirstName(), e.getLastName(),
                e.getPatronymic(), e.getPhone(), e.getSpecialization(), e.getHireDate(), e.getStatus());
    }

    @GetMapping
    public List<EmployeeDto> findAll(@RequestParam(required = false) String specialization,
                                     @RequestParam(required = false) EmployeeStatus status) {
        return service.findFiltered(specialization, status).stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}")
    public EmployeeDto findById(@PathVariable Integer id) {
        return toDto(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeDto create(@RequestBody EmployeeDto d) {
        return toDto(service.create(new Employee(d.employeeNumber(), d.firstName(), d.lastName(),
                d.patronymic(), d.phone(), d.specialization(), d.hireDate(), d.status())));
    }

    @PutMapping("/{id}")
    public EmployeeDto update(@PathVariable Integer id, @RequestBody EmployeeDto d) {
        return toDto(service.update(id, new Employee(id, d.firstName(), d.lastName(),
                d.patronymic(), d.phone(), d.specialization(), d.hireDate(), d.status())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }

    @GetMapping("/me")
    public EmployeeDto findMe(
            @AuthenticationPrincipal CustomUserDetails user) {

        return toDto(service.findById(user.getEmployeeId()));
    }
}
