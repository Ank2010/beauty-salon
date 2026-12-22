package com.example.beautysalon.dto;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.example.beautysalon.model.PaymentMethod;
import com.example.beautysalon.model.PaymentStatus;

public record PaymentDto(Integer id, BigDecimal amount, LocalDate paymentDate, PaymentMethod paymentMethod, PaymentStatus paymentStatus, Integer appointmentId) {}
