package com.example.beautysalon.service;


import lombok.extern.slf4j.Slf4j;

import org.springframework.security.access.AccessDeniedException;

import com.example.beautysalon.model.Appointment;
import com.example.beautysalon.model.AppointmentStatus;
import com.example.beautysalon.model.Schedule;
import com.example.beautysalon.repository.AppointmentRepository;
import com.example.beautysalon.exception.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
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

        Appointment saved = repository.save(item);

        log.info("Создана запись: id={}, статус={}",
                saved.getId(),
                saved.getStatus());

        return saved;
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

        Appointment saved = repository.save(existing);
        log.info("Изменение: запись — сохранение выполнено в сервисе");
        return saved;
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
        log.info("Удаление: запись — операция выполнена в сервисе");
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

    @Transactional
    public Appointment cancel(Integer id, String clientPhone) {

        Appointment appointment = findById(id);

        if (clientPhone != null &&
                !clientPhone.equals(
                        appointment.getClient().getPhone())) {

            log.warn("Попытка отменить чужую запись: id={}", id);
            throw new AccessDeniedException(
                    "Нельзя отменить чужую запись"
            );
        }

        if (appointment.getStatus() != AppointmentStatus.UNCONFIRMED
                && appointment.getStatus() != AppointmentStatus.CONFIRMED) {

            throw new BusinessLogicException(
                    "Эту запись нельзя отменить"
            );
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);

        Appointment saved = repository.save(appointment);

        log.info("Отменена запись: id={}", id);

        return saved;
    }

    @Transactional
    public Appointment confirm(Integer id) {

        Appointment appointment = findById(id);

        if (appointment.getStatus() != AppointmentStatus.UNCONFIRMED) {

            throw new BusinessLogicException(
                    "Подтвердить можно только неподтвержденную запись"
            );
        }

        checkShift(appointment);
        checkConflict(appointment, id);

        appointment.setStatus(AppointmentStatus.CONFIRMED);

        Appointment saved = repository.save(appointment);

        log.info("Подтверждена запись: id={}", id);

        return saved;
    }
}