package com.example.beautysalon.controller;

import com.example.beautysalon.security.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.example.beautysalon.dto.ClientDto;
import com.example.beautysalon.service.ClientService;
import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientService service;
    
    public ClientController(ClientService service) {
        this.service = service;
        
    }
    private ClientDto toDto(com.example.beautysalon.model.Client e) {
        return new ClientDto(e.getPhone(), e.getFirstName(), e.getLastName(), e.getPatronymic(), e.getEmail(), e.getRegistrationDate());
    }
    @GetMapping
    public List<ClientDto> findAll() {
        return service.findAll().stream().map(this::toDto).toList();
    }
    @GetMapping("/{phone}")
    public ClientDto findById(@PathVariable String phone) {
        return toDto(service.findById(phone));
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDto create(@RequestBody ClientDto d) {
        return toDto(service.create(new Client(d.firstName(), d.lastName(), d.patronymic(), d.phone(), d.email(), d.registrationDate())));
    }
    @PutMapping("/{phone}")
    public ClientDto update(@PathVariable String phone, @RequestBody ClientDto d) {
        return toDto(service.update(phone, new Client(d.firstName(), d.lastName(), d.patronymic(), phone, d.email(), d.registrationDate())));
    }
    @DeleteMapping("/{phone}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String phone) {
        service.delete(phone);
    }

    @GetMapping("/me")
    public ClientDto findMe(
            @AuthenticationPrincipal CustomUserDetails user) {

        return toDto(service.findById(user.getClientPhone()));
    }
    
}
