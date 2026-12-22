package com.example.beautysalon.service;

import com.example.beautysalon.model.Schedule;
import com.example.beautysalon.repository.ScheduleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.NoSuchElementException;
import com.example.beautysalon.model.ScheduleKey;

@Service
@Transactional(readOnly = true)
public class ScheduleService {
    private final ScheduleRepository repository;

    public ScheduleService(ScheduleRepository repository) {
        this.repository = repository;
    }

    public List<Schedule> findAll() {
        return repository.findAll();
    }

    public Schedule findById(ScheduleKey id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Schedule: объект не найден"));
    }

    @Transactional
    public Schedule create(Schedule item) {
        if (item == null) throw new IllegalArgumentException("Объект обязателен");
        if (repository.existsById(item.getKey()))
            throw new IllegalArgumentException("Объект с таким ключом уже существует");
        return repository.save(item);
    }

    @Transactional
    public Schedule update(ScheduleKey id, Schedule updated) {
        if (updated == null) throw new IllegalArgumentException("Объект обязателен");
        Schedule existing = findById(id);
        existing.setEndTime(updated.getEndTime());
        existing.setEmployee(updated.getEmployee());
        return repository.save(existing);
    }

    @Transactional
    public void delete(ScheduleKey id) {
        if (!repository.existsById(id))
            throw new NoSuchElementException("Schedule: объект не найден");
        repository.deleteById(id);
    }
}
