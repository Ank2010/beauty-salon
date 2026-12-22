package com.example.beautysalon.service;

import com.example.beautysalon.model.Appointment;
import com.example.beautysalon.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Transactional(readOnly = true)
public class AppointmentService {
    private final AppointmentRepository repository;

    public AppointmentService(AppointmentRepository repository) {
        this.repository = repository;
    }

    public List<Appointment> findAll() {
        return repository.findAll();
    }

    public Appointment findById(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment: объект не найден"));
    }

    @Transactional
    public Appointment create(Appointment item) {
        if (item == null) throw new IllegalArgumentException("Объект обязателен");
        if (repository.existsById(item.getId()))
            throw new IllegalArgumentException("Объект с таким ключом уже существует");
        return repository.save(item);
    }

    @Transactional
    public Appointment update(Integer id, Appointment updated) {
        if (updated == null) throw new IllegalArgumentException("Объект обязателен");
        Appointment existing = findById(id);
        existing.setAppointmentTime(updated.getAppointmentTime());
        existing.setComment(updated.getComment());
        existing.setStatus(updated.getStatus());
        existing.setClient(updated.getClient());
        existing.setService(updated.getService());
        if (updated.getSchedule() == null || updated.getAppointmentDate() == null)
            throw new IllegalArgumentException("Дата и смена обязательны");
        if (!updated.getSchedule().getWorkDate().equals(updated.getAppointmentDate()))
            throw new IllegalArgumentException("Дата записи не совпадает с датой смены");
        existing.changeScheduleAndDate(updated.getAppointmentDate(), updated.getSchedule());
        return repository.save(existing);
    }

    @Transactional
    public void delete(Integer id) {
        if (!repository.existsById(id))
            throw new NoSuchElementException("Appointment: объект не найден");
        repository.deleteById(id);
    }
}
