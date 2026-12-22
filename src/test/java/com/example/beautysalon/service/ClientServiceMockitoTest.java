package com.example.beautysalon.service;

import com.example.beautysalon.exception.ResourceAlreadyExistsException;

import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientServiceMockitoTest {
    private ClientRepository repository;
    private ClientService service;

    @BeforeEach
    void setUp() {
        repository = mock(ClientRepository.class);
        service = new ClientService(repository);
    }

    private Client sample() {
        return new Client("Анна", "Иванова", null, "+79990000001", "anna@example.com", LocalDate.of(2026, 1, 10));
    }

    @Test
    void findAllReturnsRepositoryData() {
        Client item = sample();
        when(repository.findAll()).thenReturn(List.of(item));
        assertEquals(List.of(item), service.findAll());
        verify(repository).findAll();
    }

    @Test
    void findByIdReturnsExistingEntity() {
        Client item = sample();
        when(repository.findById(item.getPhone())).thenReturn(Optional.of(item));
        assertSame(item, service.findById(item.getPhone()));
    }

    @Test
    void findByIdRejectsMissingEntity() {
        Client item = sample();
        when(repository.findById(item.getPhone())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.findById(item.getPhone()));
    }

    @Test
    void createSavesNewEntity() {
        Client item = sample();
        when(repository.existsById(item.getPhone())).thenReturn(false);
        when(repository.save(item)).thenReturn(item);
        assertSame(item, service.create(item));
        verify(repository).save(item);
    }

    @Test
    void createRejectsDuplicateKey() {
        Client item = sample();
        when(repository.existsById(item.getPhone())).thenReturn(true);
        assertThrows(ResourceAlreadyExistsException.class, () -> service.create(item));
        verify(repository, never()).save(any());
    }
}
