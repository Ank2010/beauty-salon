package com.example.beautysalon.service;

import lombok.extern.slf4j.Slf4j;
import com.example.beautysalon.model.Employee;
import com.example.beautysalon.model.EmployeeStatus;
import com.example.beautysalon.repository.EmployeeRepository;
import com.example.beautysalon.exception.InvalidDataException;
import com.example.beautysalon.exception.ResourceNotFoundException;
import com.example.beautysalon.exception.ResourceAlreadyExistsException;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
@Slf4j
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public List<Employee> findAll() {
        return repository.findAll();
    }

    public List<Employee> findFiltered(
            String specialization, EmployeeStatus status) {

        String needle = specialization == null
                ? ""
                : specialization.trim().toLowerCase(Locale.ROOT);

        if (status != null) {
            return repository
                    .findByStatusValue(status.getDatabaseValue())
                    .stream()
                    .filter(e -> needle.isEmpty()
                            || e.getSpecialization()
                            .toLowerCase(Locale.ROOT)
                            .contains(needle))
                    .toList();
        }

        if (needle.isEmpty()) {
            return repository.findAll();
        }

        Specification<Employee> spec = (root, query, cb) ->
                cb.like(
                        cb.lower(root.get("specialization")),
                        "%" + needle + "%"
                );

        return repository.findAll(spec);
    }

    public Employee findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Сотрудник с табельным номером "
                                + id + " не найден"
                ));
    }

    @Transactional
    public Employee create(Employee employee) {

        if (employee == null) {
            throw new InvalidDataException(
                    "Не переданы данные сотрудника"
            );
        }

        if (repository.existsById(
                employee.getEmployeeNumber())) {

            throw new ResourceAlreadyExistsException(
                    "Сотрудник с табельным номером "
                            + employee.getEmployeeNumber()
                            + " уже существует"
            );
        }

        if (repository.existsByPhone(employee.getPhone())) {
            throw new ResourceAlreadyExistsException(
                    "Сотрудник с номером телефона "
                            + employee.getPhone()
                            + " уже существует"
            );
        }

        Employee saved = repository.save(employee);
        log.info("Создание: сотрудника — сохранение выполнено в сервисе");
        return saved;
    }

    @Transactional
    public Employee update(Integer id, Employee updated) {

        if (updated == null) {
            throw new InvalidDataException(
                    "Не переданы новые данные сотрудника"
            );
        }

        Employee existing = findById(id);

        if (repository.existsByPhoneAndEmployeeNumberNot(
                updated.getPhone(), id)) {

            throw new ResourceAlreadyExistsException(
                    "Номер телефона " + updated.getPhone()
                            + " уже используется другим сотрудником"
            );
        }

        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setPatronymic(updated.getPatronymic());
        existing.setPhone(updated.getPhone());
        existing.setSpecialization(updated.getSpecialization());
        existing.setHireDate(updated.getHireDate());
        existing.setStatus(updated.getStatus());

        Employee saved = repository.save(existing);
        log.info("Изменение: сотрудника — сохранение выполнено в сервисе");
        return saved;
    }

    @Transactional
    public void delete(Integer id) {
        Employee existing = findById(id);
        repository.delete(existing);
        log.info("Удаление: сотрудника — операция выполнена в сервисе");
    }
}