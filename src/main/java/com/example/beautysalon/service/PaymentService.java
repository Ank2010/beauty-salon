package com.example.beautysalon.service;

import com.example.beautysalon.model.Payment;
import com.example.beautysalon.repository.PaymentRepository;
import com.example.beautysalon.exception.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Оплата с ID " + id + " не найдена"
                ));
    }

    @Transactional
    public Payment create(Payment item) {

        if (item == null) {
            throw new InvalidDataException(
                    "Не переданы данные оплаты"
            );
        }

        if (repository.existsById(item.getId())) {
            throw new ResourceAlreadyExistsException(
                    "Оплата с ID " + item.getId()
                            + " уже существует"
            );
        }

        if (repository.existsByAppointmentId(
                item.getAppointment().getId())) {

            throw new PaymentAlreadyExistsException(
                    "Для записи с ID "
                            + item.getAppointment().getId()
                            + " уже существует оплата"
            );
        }

        return repository.save(item);
    }

    @Transactional
    public Payment update(Integer id, Payment updated) {

        if (updated == null) {
            throw new InvalidDataException(
                    "Не переданы новые данные оплаты"
            );
        }

        Payment existing = findById(id);

        if (repository.existsByAppointmentIdAndIdNot(
                updated.getAppointment().getId(), id)) {

            throw new PaymentAlreadyExistsException(
                    "Для записи с ID "
                            + updated.getAppointment().getId()
                            + " уже существует другая оплата"
            );
        }

        existing.setAmount(updated.getAmount());

        existing.updatePaymentDetails(
                updated.getPaymentDate(),
                updated.getPaymentMethod(),
                updated.getPaymentStatus()
        );

        existing.setAppointment(updated.getAppointment());

        return repository.save(existing);
    }

    @Transactional
    public void delete(Integer id) {

        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Невозможно удалить оплату с ID "
                            + id + ": оплата не найдена"
            );
        }

        repository.deleteById(id);
    }
}