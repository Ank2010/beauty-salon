package com.example.beautysalon.controller;

import com.example.beautysalon.dto.AppointmentDto;
import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.*;
import com.example.beautysalon.service.AppointmentService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService service;
    private final AppointmentRepository repository;
    private final ClientRepository clients;
    private final ServiceRepository services;
    private final ScheduleRepository schedules;

    public AppointmentController(AppointmentService service, ClientRepository clients,
                                 ServiceRepository services, ScheduleRepository schedules,
                                 AppointmentRepository repository) {
        this.service = service;
        this.clients = clients;
        this.services = services;
        this.schedules = schedules;
        this.repository = repository;
    }

    private AppointmentDto toDto(Appointment a) {
        return new AppointmentDto(a.getId(), a.getAppointmentDate(), a.getAppointmentTime(),
                a.getComment(), a.getStatus(), a.getClient().getPhone(), a.getService().getName(),
                a.getWorkplaceId(), a.getShiftStartTime());
    }

    @GetMapping
    public List<AppointmentDto> findAll(@RequestParam(required = false) LocalDate date,
                                        @RequestParam(required = false) String clientPhone) {
        Specification<Appointment> spec = (root, query, cb) -> cb.conjunction();
        if (date != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("appointmentDate"), date));
        }
        if (clientPhone != null && !clientPhone.isBlank()) {
            String phone = clientPhone.trim();
            spec = spec.and((root, query, cb) -> cb.equal(root.get("client").get("phone"), phone));
        }
        return repository.findAll(spec).stream().map(this::toDto).toList();
    }

    @GetMapping("/{id}")
    public AppointmentDto findById(@PathVariable Integer id) {
        return toDto(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentDto create(@RequestBody AppointmentDto d) {
        return toDto(service.create(new Appointment(d.id(), d.appointmentDate(), d.appointmentTime(),
                d.comment(), d.status(), client(d.clientPhone()), salonService(d.serviceName()), schedule(d))));
    }

    @PutMapping("/{id}")
    public AppointmentDto update(@PathVariable Integer id, @RequestBody AppointmentDto d) {
        return toDto(service.update(id, new Appointment(id, d.appointmentDate(), d.appointmentTime(),
                d.comment(), d.status(), client(d.clientPhone()), salonService(d.serviceName()), schedule(d))));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }

    private Client client(String phone) {
        if (phone == null) throw new IllegalArgumentException("clientPhone обязателен");
        return clients.findById(phone).orElseThrow(() -> new NoSuchElementException("Клиент не найден: " + phone));
    }

    private com.example.beautysalon.model.Service salonService(String name) {
        if (name == null) throw new IllegalArgumentException("serviceName обязателен");
        return services.findById(name).orElseThrow(() -> new NoSuchElementException("Услуга не найдена: " + name));
    }

    private Schedule schedule(AppointmentDto d) {
        if (d.workplaceId() == null || d.appointmentDate() == null || d.shiftStartTime() == null)
            throw new IllegalArgumentException("Ключ смены обязателен");
        return schedules.findById(new ScheduleKey(d.workplaceId(), d.appointmentDate(), d.shiftStartTime()))
                .orElseThrow(() -> new NoSuchElementException("Смена не найдена"));
    }
}
