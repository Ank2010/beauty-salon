package com.example.beautysalon.service;

import com.example.beautysalon.exception.ResourceAlreadyExistsException;

import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.ScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScheduleServiceMockitoTest {
    private ScheduleRepository repository;
    private ScheduleService service;

    @BeforeEach
    void setUp() {
        repository = mock(ScheduleRepository.class);
        service = new ScheduleService(repository);
    }

    private Schedule sample() {
        return new Schedule(1, LocalDate.of(2026, 11, 20), LocalTime.of(9, 0), LocalTime.of(17, 0), new Employee(1, "Анна", "Иванова", null, "+79990000002", "Маникюр", LocalDate.of(2025, 1, 10), EmployeeStatus.WORKING));
    }

    @Test
    void findAllReturnsRepositoryData() {
        Schedule item = sample();
        when(repository.findAll()).thenReturn(List.of(item));
        assertEquals(List.of(item), service.findAll());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsExistingEntity() {
        Schedule item = sample();
        when(repository.findById(item.getKey())).thenReturn(Optional.of(item));
        assertSame(item, service.findById(item.getKey()));
    }

    @Test
    void findByIdRejectsMissingEntity() {
        Schedule item = sample();
        when(repository.findById(item.getKey())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.findById(item.getKey()));
    }

    @Test
    void createSavesNewEntity() {
        Schedule item = sample();
        when(repository.existsById(item.getKey())).thenReturn(false);
        when(repository.save(item)).thenReturn(item);
        assertSame(item, service.create(item));
        verify(repository).save(item);
    }

    @Test
    void createRejectsDuplicateKey() {
        Schedule item = sample();
        when(repository.existsById(item.getKey())).thenReturn(true);
        assertThrows(ResourceAlreadyExistsException.class, () -> service.create(item));
        verify(repository, never()).save(any());
    }


}
