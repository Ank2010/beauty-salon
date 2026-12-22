package com.example.beautysalon.service;

import lombok.extern.slf4j.Slf4j;
import com.example.beautysalon.model.Client;
import com.example.beautysalon.repository.ClientRepository;
import com.example.beautysalon.exception.ResourceNotFoundException;
import com.example.beautysalon.exception.ResourceAlreadyExistsException;
import com.example.beautysalon.exception.InvalidDataException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@Slf4j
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
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Клиент с номером телефона " + id + " не найден"
                ));
    }

    @Transactional
    public Client create(Client item) {

        if (item == null) {
            throw new InvalidDataException(
                    "Не переданы данные создаваемого клиента"
            );
        }

        if (repository.existsById(item.getPhone())) {
            throw new ResourceAlreadyExistsException(
                    "Клиент с номером телефона "
                            + item.getPhone() + " уже существует"
            );
        }

        if (item.getEmail() != null
                && repository.existsByEmail(item.getEmail())) {

            throw new ResourceAlreadyExistsException(
                    "Клиент с email " + item.getEmail()
                            + " уже существует"
            );
        }

        Client saved = repository.save(item);
        log.info("Создание: клиента — сохранение выполнено в сервисе");
        return saved;
    }

    @Transactional
    public Client update(String id, Client updated) {

        if (updated == null) {
            throw new InvalidDataException(
                    "Не переданы новые данные клиента"
            );
        }

        Client existing = findById(id);

        if (updated.getEmail() != null
                && repository.existsByEmailAndPhoneNot(
                updated.getEmail(), id)) {

            throw new ResourceAlreadyExistsException(
                    "Email " + updated.getEmail()
                            + " уже используется другим клиентом"
            );
        }

        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setPatronymic(updated.getPatronymic());
        existing.setEmail(updated.getEmail());
        existing.setRegistrationDate(updated.getRegistrationDate());

        Client saved = repository.save(existing);
        log.info("Изменение: клиента — сохранение выполнено в сервисе");
        return saved;
    }

    @Transactional
    public void delete(String id) {

        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Невозможно удалить клиента: клиент с номером "
                            + id + " не найден"
            );
        }

        repository.deleteById(id);
        log.info("Удаление: клиента — операция выполнена в сервисе");
    }
}