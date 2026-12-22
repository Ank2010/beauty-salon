package com.example.beautysalon.service;

import com.example.beautysalon.exception.ResourceAlreadyExistsException;

import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.ServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ServiceServiceMockitoTest {
    private ServiceRepository repository;
    private ServiceService service;

    @BeforeEach
    void setUp() {
        repository = mock(ServiceRepository.class);
        service = new ServiceService(repository);
    }

    private com.example.beautysalon.model.Service sample() {
        return new com.example.beautysalon.model.Service("Маникюр", "Ногтевой сервис", "Описание", 60, new BigDecimal("1500.00"));
    }

    @Test
    void findAllReturnsRepositoryData() {
        com.example.beautysalon.model.Service item = sample();
        when(repository.findAll()).thenReturn(List.of(item));
        assertEquals(List.of(item), service.findAll());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsExistingEntity() {
        com.example.beautysalon.model.Service item = sample();
        when(repository.findById(item.getName())).thenReturn(Optional.of(item));
        assertSame(item, service.findById(item.getName()));
    }

    @Test
    void findByIdRejectsMissingEntity() {
        com.example.beautysalon.model.Service item = sample();
        when(repository.findById(item.getName())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.findById(item.getName()));
    }

    @Test
    void createSavesNewEntity() {
        com.example.beautysalon.model.Service item = sample();
        when(repository.existsById(item.getName())).thenReturn(false);
        when(repository.save(item)).thenReturn(item);
        assertSame(item, service.create(item));
        verify(repository).save(item);
    }

    @Test
    void createRejectsDuplicateKey() {
        com.example.beautysalon.model.Service item = sample();
        when(repository.existsById(item.getName())).thenReturn(true);
        assertThrows(ResourceAlreadyExistsException.class, () -> service.create(item));
        verify(repository, never()).save(any());
    }
}
