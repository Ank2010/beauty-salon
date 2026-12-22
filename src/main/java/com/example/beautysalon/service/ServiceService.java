
package com.example.beautysalon.service;

import com.example.beautysalon.model.Service;
import com.example.beautysalon.repository.ServiceRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@org.springframework.stereotype.Service
@Transactional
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
                .orElseThrow(() -> new IllegalArgumentException(
                        "Услуга не найдена: " + name
                ));
    }

    public Service create(Service service) {
        if (repository.existsById(service.getName())) {
            throw new IllegalArgumentException(
                    "Услуга с таким названием уже существует"
            );
        }

        return repository.save(service);
    }

    public Service update(String name, Service updatedService) {
        Service existing = findById(name);

        existing.setCategory(updatedService.getCategory());
        existing.setDescription(updatedService.getDescription());
        existing.setDuration(updatedService.getDuration());
        existing.setPrice(updatedService.getPrice());

        return repository.save(existing);
    }

    public void delete(String name) {
        Service existing = findById(name);
        repository.delete(existing);
    }
}
