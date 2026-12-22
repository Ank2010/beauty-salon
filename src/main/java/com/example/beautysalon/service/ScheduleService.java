package com.example.beautysalon.service;

import lombok.extern.slf4j.Slf4j;
import com.example.beautysalon.model.Schedule;
import com.example.beautysalon.model.ScheduleKey;
import com.example.beautysalon.repository.ScheduleRepository;
import com.example.beautysalon.exception.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@Slf4j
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
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Рабочая смена не найдена: место "
                                + id.getWorkplaceId()
                                + ", дата " + id.getWorkDate()
                                + ", начало " + id.getStartTime()
                ));
    }

    @Transactional
    public Schedule create(Schedule item) {

        if (item == null) {
            throw new InvalidDataException(
                    "Не переданы данные рабочей смены"
            );
        }

        if (repository.existsById(item.getKey())) {
            throw new ResourceAlreadyExistsException(
                    "Рабочая смена с таким ключом уже существует"
            );
        }

        checkConflict(item, null);

        Schedule saved = repository.save(item);
        log.info("Создание: смену — сохранение выполнено в сервисе");
        return saved;
    }

    @Transactional
    public Schedule update(ScheduleKey id, Schedule updated) {

        if (updated == null) {
            throw new InvalidDataException(
                    "Не переданы новые данные рабочей смены"
            );
        }

        Schedule existing = findById(id);

        Schedule candidate = new Schedule(
                existing.getWorkplaceId(),
                existing.getWorkDate(),
                existing.getStartTime(),
                updated.getEndTime(),
                updated.getEmployee()
        );

        checkConflict(candidate, id);

        existing.setEndTime(candidate.getEndTime());
        existing.setEmployee(candidate.getEmployee());

        Schedule saved = repository.save(existing);
        log.info("Изменение: смену — сохранение выполнено в сервисе");
        return saved;
    }

    @Transactional
    public void delete(ScheduleKey id) {

        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Невозможно удалить смену: смена не найдена"
            );
        }

        repository.deleteById(id);
        log.info("Удаление: смену — операция выполнена в сервисе");
    }

    private void checkConflict(
            Schedule item, ScheduleKey excludedKey) {

        List<Schedule> schedules =
                repository.findByKeyWorkDate(item.getWorkDate());

        for (Schedule existing : schedules) {

            if (existing.getKey().equals(excludedKey)) {
                continue;
            }

            boolean overlap =
                    item.getStartTime().isBefore(existing.getEndTime())
                            && item.getEndTime().isAfter(existing.getStartTime());

            if (!overlap) {
                continue;
            }

            if (item.getWorkplaceId()
                    .equals(existing.getWorkplaceId())) {

                throw new ScheduleConflictException(
                        "Рабочее место " + item.getWorkplaceId()
                                + " уже занято с "
                                + existing.getStartTime()
                                + " до " + existing.getEndTime()
                );
            }

            if (item.getEmployee().getEmployeeNumber()
                    .equals(existing.getEmployee().getEmployeeNumber())) {

                throw new ScheduleConflictException(
                        "Сотрудник уже работает в другой смене с "
                                + existing.getStartTime()
                                + " до " + existing.getEndTime()
                );
            }
        }
    }

    @Transactional(readOnly = true)
    public List<Schedule> findByEmployee(Integer employeeNumber) {
        return repository.findByEmployeeEmployeeNumber(
                employeeNumber);
    }
}