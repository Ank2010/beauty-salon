package com.example.beautysalon.service;

import com.example.beautysalon.exception.ResourceAlreadyExistsException;

import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeServiceMockitoTest {
    private EmployeeRepository repository;
    private EmployeeService service;

    @BeforeEach
    void setUp() {
        repository = mock(EmployeeRepository.class);
        service = new EmployeeService(repository);
    }

    private Employee sample() {
        return new Employee(1, "Анна", "Иванова", null, "+79990000002", "Маникюр", LocalDate.of(2025, 1, 10), EmployeeStatus.WORKING);
    }

    @Test
    void findAllReturnsRepositoryData() {
        Employee item = sample();
        when(repository.findAll()).thenReturn(List.of(item));
        assertEquals(List.of(item), service.findAll());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsExistingEntity() {
        Employee item = sample();
        when(repository.findById(item.getEmployeeNumber())).thenReturn(Optional.of(item));
        assertSame(item, service.findById(item.getEmployeeNumber()));
    }

    @Test
    void findByIdRejectsMissingEntity() {
        Employee item = sample();
        when(repository.findById(item.getEmployeeNumber())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.findById(item.getEmployeeNumber()));
    }

    @Test
    void createSavesNewEntity() {
        Employee item = sample();
        when(repository.existsById(item.getEmployeeNumber())).thenReturn(false);
        when(repository.save(item)).thenReturn(item);
        assertSame(item, service.create(item));
        verify(repository).save(item);
    }

    @Test
    void createRejectsDuplicateKey() {
        Employee item = sample();
        when(repository.existsById(item.getEmployeeNumber())).thenReturn(true);
        assertThrows(ResourceAlreadyExistsException.class, () -> service.create(item));
        verify(repository, never()).save(any());
    }
}
