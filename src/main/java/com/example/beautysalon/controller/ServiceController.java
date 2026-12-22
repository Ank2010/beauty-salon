package com.example.beautysalon.controller;
import com.example.beautysalon.dto.ServiceDto;
import com.example.beautysalon.service.ServiceService;
import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/services")
public class ServiceController {
    private final ServiceService service;
    private final ServiceRepository repository;
    
    public ServiceController(ServiceService service, ServiceRepository repository) {
        this.service = service;
        this.repository = repository;
        
    }
    private ServiceDto toDto(com.example.beautysalon.model.Service e) {
        return new ServiceDto(e.getName(), e.getCategory(), e.getDescription(), e.getDuration(), e.getPrice());
    }
    @GetMapping
    public List<ServiceDto> findAll(@RequestParam(required = false) String category,
                                    @RequestParam(required = false) BigDecimal maxPrice,
                                    @RequestParam(required = false) Integer maxDuration) {
        return service.findFiltered(category, maxPrice, maxDuration)
                .stream()
                .map(this::toDto)
                .toList();
    }
    @GetMapping("/{name}")
    public ServiceDto findById(@PathVariable String name) {
        return toDto(service.findById(name));
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceDto create(@RequestBody ServiceDto d) {
        return toDto(service.create(new com.example.beautysalon.model.Service(d.name(), d.category(), d.description(), d.duration(), d.price())));
    }
    @PutMapping("/{name}")
    public ServiceDto update(@PathVariable String name, @RequestBody ServiceDto d) {
        return toDto(service.update(name, new com.example.beautysalon.model.Service(name, d.category(), d.description(), d.duration(), d.price())));
    }
    @DeleteMapping("/{name}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String name) {
        service.delete(name);
    }
    
}
