package com.example.beautysalon.service;

import com.example.beautysalon.model.Client;
import com.example.beautysalon.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class ClientService {
    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    public List<Client> findAll() {
        return repository.findAll();
    }

    public Client findById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Client: объект не найден"));
    }

    @Transactional
    public Client create(Client item) {
        if (item == null) throw new IllegalArgumentException("Объект обязателен");
        if (repository.existsById(item.getPhone()))
            throw new IllegalArgumentException("Объект с таким ключом уже существует");
        return repository.save(item);
    }

    @Transactional
    public Client update(String id, Client updated) {
        if (updated == null) throw new IllegalArgumentException("Объект обязателен");
        Client existing = findById(id);
        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setPatronymic(updated.getPatronymic());
        existing.setEmail(updated.getEmail());
        existing.setRegistrationDate(updated.getRegistrationDate());
        return repository.save(existing);
    }

    @Transactional
    public void delete(String id) {
        if (!repository.existsById(id))
            throw new NoSuchElementException("Client: объект не найден");
        repository.deleteById(id);
    }
}
