package com.example.beautysalon.service;

import com.example.beautysalon.model.Appointment;
import com.example.beautysalon.model.AppointmentStatus;
import com.example.beautysalon.model.Schedule;
import com.example.beautysalon.repository.AppointmentRepository;
import com.example.beautysalon.exception.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Запись с ID " + id + " не найдена"
                ));
    }

    @Transactional
    public Appointment create(Appointment item) {

        if (item == null) {
            throw new InvalidDataException(
                    "Не переданы данные записи"
            );
        }

        if (repository.existsById(item.getId())) {
            throw new ResourceAlreadyExistsException(
                    "Запись с ID " + item.getId()
                            + " уже существует"
            );
        }

        checkShift(item);
        checkConflict(item, null);

        return repository.save(item);
    }

    @Transactional
    public Appointment update(Integer id, Appointment updated) {

        if (updated == null) {
            throw new InvalidDataException(
                    "Не переданы новые данные записи"
            );
        }

        Appointment existing = findById(id);

        checkShift(updated);
        checkConflict(updated, id);

        existing.setAppointmentTime(updated.getAppointmentTime());
        existing.setComment(updated.getComment());
        existing.setStatus(updated.getStatus());
        existing.setClient(updated.getClient());
        existing.setService(updated.getService());

        existing.changeScheduleAndDate(
                updated.getAppointmentDate(),
                updated.getSchedule()
        );

        return repository.save(existing);
    }

    @Transactional
    public void delete(Integer id) {

        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Невозможно удалить запись: запись с ID "
                            + id + " не найдена"
            );
        }

        repository.deleteById(id);
    }

    private void checkShift(Appointment item) {

        Schedule schedule = item.getSchedule();

        if (schedule == null) {
            throw new InvalidDataException(
                    "Рабочая смена обязательна"
            );
        }

        if (!schedule.getWorkDate().equals(
                item.getAppointmentDate())) {

            throw new AppointmentOutsideShiftException(
                    "Дата записи не совпадает с датой смены"
            );
        }

        LocalDateTime start = LocalDateTime.of(
                item.getAppointmentDate(),
                item.getAppointmentTime()
        );

        LocalDateTime end = start.plusMinutes(
                item.getService().getDuration()
        );

        LocalDateTime shiftStart = LocalDateTime.of(
                schedule.getWorkDate(),
                schedule.getStartTime()
        );

        LocalDateTime shiftEnd = LocalDateTime.of(
                schedule.getWorkDate(),
                schedule.getEndTime()
        );

        if (start.isBefore(shiftStart)
                || end.isAfter(shiftEnd)) {

            throw new AppointmentOutsideShiftException(
                    "Услуга не помещается в рабочую смену с "
                            + schedule.getStartTime()
                            + " до " + schedule.getEndTime()
            );
        }
    }

    private void checkConflict(
            Appointment item, Integer excludedId) {

        if (item.getStatus() == AppointmentStatus.CANCELLED) {
            return;
        }

        List<Appointment> appointments =
                repository.findByAppointmentDate(
                        item.getAppointmentDate()
                );

        LocalDateTime start = LocalDateTime.of(
                item.getAppointmentDate(),
                item.getAppointmentTime()
        );

        LocalDateTime end = start.plusMinutes(
                item.getService().getDuration()
        );

        for (Appointment existing : appointments) {

            if (existing.getId().equals(excludedId)) {
                continue;
            }

            if (existing.getStatus()
                    == AppointmentStatus.CANCELLED) {
                continue;
            }

            boolean sameEmployee =
                    item.getEmployee().getEmployeeNumber()
                            .equals(existing.getEmployee()
                                    .getEmployeeNumber());

            boolean sameClient =
                    item.getClient().getPhone()
                            .equals(existing.getClient().getPhone());

            LocalDateTime existingStart = LocalDateTime.of(
                    existing.getAppointmentDate(),
                    existing.getAppointmentTime()
            );

            LocalDateTime existingEnd =
                    existingStart.plusMinutes(
                            existing.getService().getDuration()
                    );

            boolean overlap =
                    start.isBefore(existingEnd)
                            && end.isAfter(existingStart);

            if (overlap && sameEmployee) {
                throw new AppointmentConflictException(
                        "Сотрудник уже занят другой записью с "
                                + existingStart.toLocalTime()
                                + " до "
                                + existingEnd.toLocalTime()
                );
            }

            if (overlap && sameClient) {
                throw new AppointmentConflictException(
                        "У клиента уже есть другая запись с "
                                + existingStart.toLocalTime()
                                + " до "
                                + existingEnd.toLocalTime()
                );
            }
        }
    }
}