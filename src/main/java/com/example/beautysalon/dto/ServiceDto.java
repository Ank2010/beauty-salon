package com.example.beautysalon.dto;
import java.math.BigDecimal;

public record ServiceDto(String name, String category, String description, Integer duration, BigDecimal price) {}
