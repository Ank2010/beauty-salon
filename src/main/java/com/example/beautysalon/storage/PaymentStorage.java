package com.example.beautysalon.storage;

import com.example.beautysalon.model.Payment;
import java.util.List;

public interface PaymentStorage {

    void addPayment(Payment payment);

    Payment findPaymentById(Long id);

    boolean removePayment(Long id);

    List<Payment> getAllPayments();
}
