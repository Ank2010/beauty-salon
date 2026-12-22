
package com.example.beautysalon.service;

import com.example.beautysalon.model.Employee;
import com.example.beautysalon.model.EmployeeStatus;
import com.example.beautysalon.repository.EmployeeRepository;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public List<Employee> findAll() {
        return repository.findAll();
    }

    public List<Employee> findFiltered(String specialization, EmployeeStatus status) {
        String needle = specialization == null ? "" : specialization.trim().toLowerCase(Locale.ROOT);
        if (status != null) {
            // PostgreSQL ENUM нельзя напрямую сравнивать с varchar-параметром.
            // В репозитории явно приводим колонку к text.
            return repository.findByStatusValue(status.getDatabaseValue()).stream()
                    .filter(e -> needle.isEmpty() || e.getSpecialization().toLowerCase(Locale.ROOT).contains(needle))
                    .toList();
        }
        if (needle.isEmpty()) return repository.findAll();
        Specification<Employee> spec = (root, query, cb) ->
                cb.like(cb.lower(root.get("specialization")), "%" + needle + "%");
        return repository.findAll(spec);
    }

    public Employee findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Сотрудник не найден: " + id
                        )
                );
    }

    @Transactional
    public Employee create(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException(
                    "Сотрудник обязателен"
            );
        }

        if (repository.existsById(
                employee.getEmployeeNumber())) {
            throw new IllegalArgumentException(
                    "Сотрудник с таким номером уже существует"
            );
        }

        return repository.save(employee);
    }

    @Transactional
    public Employee update(Integer id, Employee updated) {
        if (updated == null) {
            throw new IllegalArgumentException(
                    "Сотрудник обязателен"
            );
        }

        Employee existing = findById(id);

        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setPatronymic(updated.getPatronymic());
        existing.setPhone(updated.getPhone());
        existing.setSpecialization(updated.getSpecialization());
        existing.setHireDate(updated.getHireDate());
        existing.setStatus(updated.getStatus());

        return repository.save(existing);
    }

    @Transactional
    public void delete(Integer id) {
        Employee existing = findById(id);
        repository.delete(existing);
    }
}

