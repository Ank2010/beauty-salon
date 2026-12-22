package com.example.beautysalon.service;

import com.example.beautysalon.exception.ResourceAlreadyExistsException;

import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentServiceMockitoTest {
    private PaymentRepository repository;
    private PaymentService service;

    @BeforeEach
    void setUp() {
        repository = mock(PaymentRepository.class);
        service = new PaymentService(repository);
    }

    private Payment sample() {
        return new Payment(1, new BigDecimal("1500.00"), null, null, PaymentStatus.UNPAID, new Appointment(1, LocalDate.of(2026, 11, 20), LocalTime.of(10, 0), null, AppointmentStatus.CONFIRMED, new Client("Анна", "Иванова", null, "+79990000001", null, LocalDate.of(2026, 1, 10)), new com.example.beautysalon.model.Service("Маникюр", "Ногтевой сервис", null, 60, new BigDecimal("1500.00")), new Schedule(1, LocalDate.of(2026, 11, 20), LocalTime.of(9, 0), LocalTime.of(17, 0), new Employee(1, "Ольга", "Петрова", null, "+79990000002", "Маникюр", LocalDate.of(2025, 1, 10), EmployeeStatus.WORKING))));
    }

    @Test
    void findAllReturnsRepositoryData() {
        Payment item = sample();
        when(repository.findAll()).thenReturn(List.of(item));
        assertEquals(List.of(item), service.findAll());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsExistingEntity() {
        Payment item = sample();
        when(repository.findById(item.getId())).thenReturn(Optional.of(item));
        assertSame(item, service.findById(item.getId()));
    }

    @Test
    void findByIdRejectsMissingEntity() {
        Payment item = sample();
        when(repository.findById(item.getId())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.findById(item.getId()));
    }

    @Test
    void createSavesNewEntity() {
        Payment item = sample();
        when(repository.existsById(item.getId())).thenReturn(false);
        when(repository.save(item)).thenReturn(item);
        assertSame(item, service.create(item));
        verify(repository).save(item);
    }

    @Test
    void createRejectsDuplicateKey() {
        Payment item = sample();
        when(repository.existsById(item.getId())).thenReturn(true);
        assertThrows(ResourceAlreadyExistsException.class, () -> service.create(item));
        verify(repository, never()).save(any());
    }
}
