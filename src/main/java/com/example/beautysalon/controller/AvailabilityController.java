package com.example.beautysalon.controller;

import com.example.beautysalon.dto.AvailableSlotDto;
import com.example.beautysalon.service.AvailabilityService;
import com.example.beautysalon.security.CustomUserDetails;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/availability")
@RequiredArgsConstructor
public class AvailabilityController {

    private final AvailabilityService service;

    @GetMapping
    public List<AvailableSlotDto> findAvailable(
            @RequestParam String serviceName,
            @RequestParam LocalDate date,
            @AuthenticationPrincipal CustomUserDetails user) {

        return service.findAvailable(
                serviceName,
                date,
                user.getClientPhone()
        );
    }
}