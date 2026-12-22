package com.example.beautysalon.storage;

import com.example.beautysalon.model.Payment;
import java.util.List;

public interface PaymentStorage {

    void addPayment(Payment payment);

    Payment findPaymentById(Integer id);

    boolean removePayment(Integer id);

    List<Payment> getAllPayments();
}
