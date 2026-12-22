package com.example.beautysalon.service;

import com.example.beautysalon.model.Payment;
import com.example.beautysalon.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class PaymentService {
    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    public List<Payment> findAll() {
        return repository.findAll();
    }

    public Payment findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Payment: объект не найден"));
    }

    @Transactional
    public Payment create(Payment item) {
        if (item == null) throw new IllegalArgumentException("Объект обязателен");
        if (repository.existsById(item.getId()))
            throw new IllegalArgumentException("Объект с таким ключом уже существует");
        return repository.save(item);
    }

    @Transactional
    public Payment update(Integer id, Payment updated) {
        if (updated == null) throw new IllegalArgumentException("Объект обязателен");
        Payment existing = findById(id);
        existing.setAmount(updated.getAmount());
        existing.updatePaymentDetails(updated.getPaymentDate(), updated.getPaymentMethod(), updated.getPaymentStatus());
        existing.setAppointment(updated.getAppointment());
        return repository.save(existing);
    }

    @Transactional
    public void delete(Integer id) {
        if (!repository.existsById(id))
            throw new NoSuchElementException("Payment: объект не найден");
        repository.deleteById(id);
    }
}
