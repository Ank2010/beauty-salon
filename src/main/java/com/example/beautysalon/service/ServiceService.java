package com.example.beautysalon.service;

import lombok.extern.slf4j.Slf4j;
import com.example.beautysalon.model.Service;
import com.example.beautysalon.repository.ServiceRepository;

import com.example.beautysalon.exception.InvalidDataException;
import com.example.beautysalon.exception.ResourceNotFoundException;
import com.example.beautysalon.exception.ResourceAlreadyExistsException;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@org.springframework.stereotype.Service
@Transactional
@Slf4j
public class ServiceService {

    private final ServiceRepository repository;

    public ServiceService(ServiceRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Service> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Service> findFiltered(
            String category,
            BigDecimal maxPrice,
            Integer maxDuration) {

        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new InvalidDataException(
                    "Максимальная стоимость не может быть отрицательной"
            );
        }

        if (maxDuration != null && maxDuration <= 0) {
            throw new InvalidDataException(
                    "Максимальная длительность должна быть положительной"
            );
        }

        Specification<Service> specification =
                (root, query, cb) -> cb.conjunction();

        if (category != null && !category.isBlank()) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(
                                    cb.lower(root.get("category")),
                                    category.toLowerCase(
                                            java.util.Locale.ROOT
                                    )
                            )
            );
        }

        if (maxPrice != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.lessThanOrEqualTo(
                                    root.get("price"),
                                    maxPrice
                            )
            );
        }

        if (maxDuration != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.lessThanOrEqualTo(
                                    root.get("duration"),
                                    maxDuration
                            )
            );
        }

        return repository.findAll(specification);
    }

    @Transactional(readOnly = true)
    public Service findById(String name) {

        return repository.findById(name)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Услуга с названием " + name + " не найдена"
                ));
    }

    public Service create(Service service) {

        if (service == null) {
            throw new InvalidDataException(
                    "Не переданы данные услуги"
            );
        }

        if (repository.existsById(service.getName())) {
            throw new ResourceAlreadyExistsException(
                    "Услуга с названием " + service.getName()
                            + " уже существует"
            );
        }

        Service saved = repository.save(service);
        log.info("Создание: услугу — сохранение выполнено в сервисе");
        return saved;
    }

    public Service update(String name, Service updatedService) {

        if (updatedService == null) {
            throw new InvalidDataException(
                    "Не переданы новые данные услуги"
            );
        }

        Service existing = findById(name);

        existing.setCategory(updatedService.getCategory());
        existing.setDescription(updatedService.getDescription());
        existing.setDuration(updatedService.getDuration());
        existing.setPrice(updatedService.getPrice());

        Service saved = repository.save(existing);
        log.info("Изменение: услугу — сохранение выполнено в сервисе");
        return saved;
    }

    public void delete(String name) {
        Service existing = findById(name);
        repository.delete(existing);
        log.info("Удаление: услугу — операция выполнена в сервисе");
    }
}