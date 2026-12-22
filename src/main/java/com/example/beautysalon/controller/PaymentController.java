package com.example.beautysalon.controller;

import com.example.beautysalon.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.example.beautysalon.exception.InvalidDataException;
import com.example.beautysalon.exception.ResourceNotFoundException;

import com.example.beautysalon.dto.PaymentDto;
import com.example.beautysalon.service.PaymentService;
import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService service;
    private final AppointmentRepository appointments;
    public PaymentController(PaymentService service, AppointmentRepository appointments) {
        this.service = service;
        this.appointments = appointments;
    }
    private PaymentDto toDto(com.example.beautysalon.model.Payment e) {
        return new PaymentDto(e.getId(), e.getAmount(), e.getPaymentDate(), e.getPaymentMethod(), e.getPaymentStatus(), e.getAppointment().getId());
    }
    @GetMapping
    public List<PaymentDto> findAll() {
        return service.findAll().stream().map(this::toDto).toList();
    }
    @GetMapping("/{id}")
    public PaymentDto findById(@PathVariable Integer id) {
        return toDto(service.findById(id));
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentDto create(@RequestBody PaymentDto d) {
        return toDto(service.create(new Payment(d.id(), d.amount(), d.paymentDate(), d.paymentMethod(), d.paymentStatus(), appointment(d.appointmentId()))));
    }
    @PutMapping("/{id}")
    public PaymentDto update(@PathVariable Integer id, @RequestBody PaymentDto d) {
        return toDto(service.update(id, new Payment(id, d.amount(), d.paymentDate(), d.paymentMethod(), d.paymentStatus(), appointment(d.appointmentId()))));
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
    private Appointment appointment(Integer id) {

        if (id == null) {
            throw new InvalidDataException(
                    "ID записи клиента обязателен"
            );
        }

        return appointments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Запись с ID " + id + " не найдена"
                ));
    }

    @GetMapping("/my")
    public List<PaymentDto> findMy(
            @AuthenticationPrincipal CustomUserDetails user) {

        return service.findByClient(user.getClientPhone())
                .stream()
                .map(this::toDto)
                .toList();
    }
}
