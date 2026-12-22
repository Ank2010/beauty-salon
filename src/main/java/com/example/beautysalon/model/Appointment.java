package com.example.beautysalon.model;

import com.example.beautysalon.exception.InvalidDataException;
import com.example.beautysalon.exception.AppointmentOutsideShiftException;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnTransformer;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @Column(name = "appointment_id")
    private Integer id;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "appointment_time", nullable = false)
    private LocalTime appointmentTime;

    @Column(name = "comment", columnDefinition = "text")
    private String comment;

    @Convert(converter = AppointmentStatusConverter.class)
    @Column(name = "status", nullable = false,
            columnDefinition = "appointment_status")
    @ColumnTransformer(write = "?::appointment_status")
    private AppointmentStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_phone", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_name", nullable = false)
    private Service service;

    @Column(name = "workplace_id", nullable = false)
    private Integer workplaceId;

    @Column(name = "shift_start_time", nullable = false)
    private LocalTime shiftStartTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({
            @JoinColumn(
                    name = "workplace_id",
                    referencedColumnName = "workplace_id",
                    insertable = false,
                    updatable = false
            ),
            @JoinColumn(
                    name = "appointment_date",
                    referencedColumnName = "work_date",
                    insertable = false,
                    updatable = false
            ),
            @JoinColumn(
                    name = "shift_start_time",
                    referencedColumnName = "start_time",
                    insertable = false,
                    updatable = false
            )
    })
    private Schedule schedule;

    protected Appointment() {
    }

    public Appointment(Integer id, LocalDate appointmentDate,
                       LocalTime appointmentTime, String comment,
                       AppointmentStatus status, Client client,
                       Service service, Schedule schedule) {

        if (id == null || id <= 0) {
            throw new InvalidDataException(
                    "ID записи обязателен"
            );
        }

        this.id = id;
        setAppointmentDate(appointmentDate);
        setAppointmentTime(appointmentTime);
        setComment(comment);
        setStatus(status);
        setClient(client);
        setService(service);
        setSchedule(schedule);
    }

    public Integer getId() {
        return id;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public String getComment() {
        return comment;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public Client getClient() {
        return client;
    }

    public Service getService() {
        return service;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public Employee getEmployee() {
        return schedule.getEmployee();
    }

    public Integer getWorkplaceId() {
        return workplaceId;
    }

    public LocalTime getShiftStartTime() {
        return shiftStartTime;
    }

    public void setAppointmentDate(LocalDate appointmentDate) {

        if (appointmentDate == null) {
            throw new InvalidDataException(
                    "Дата записи обязательна"
            );
        }

        if (schedule != null &&
                !schedule.getWorkDate().equals(appointmentDate)) {

            throw new AppointmentOutsideShiftException(
                    "Дата записи не совпадает с датой смены"
            );
        }

        this.appointmentDate = appointmentDate;
    }

    public void setAppointmentTime(LocalTime appointmentTime) {
        if (appointmentTime == null) {
            throw new InvalidDataException(
                    "Время записи обязательно"
            );
        }
        this.appointmentTime = appointmentTime;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setStatus(AppointmentStatus status) {
        if (status == null) {
            throw new InvalidDataException(
                    "Статус записи обязателен"
            );
        }
        this.status = status;
    }

    public void setClient(Client client) {
        if (client == null) {
            throw new InvalidDataException(
                    "Клиент обязателен"
            );
        }
        this.client = client;
    }

    public void setService(Service service) {
        if (service == null) {
            throw new InvalidDataException(
                    "Услуга обязательна"
            );
        }
        this.service = service;
    }

    public void changeScheduleAndDate(
            LocalDate date, Schedule newSchedule) {

        if (date == null) {
            throw new InvalidDataException(
                    "Дата записи обязательна"
            );
        }

        if (newSchedule == null) {
            throw new InvalidDataException(
                    "Рабочая смена обязательна"
            );
        }

        if (!date.equals(newSchedule.getWorkDate())) {
            throw new AppointmentOutsideShiftException(
                    "Дата записи не совпадает с датой смены"
            );
        }

        this.appointmentDate = date;
        this.schedule = newSchedule;
        this.workplaceId = newSchedule.getWorkplaceId();
        this.shiftStartTime = newSchedule.getStartTime();
    }

    public void setSchedule(Schedule schedule) {

        if (schedule == null) {
            throw new InvalidDataException(
                    "Смена обязательна"
            );
        }

        if (!schedule.getWorkDate().equals(appointmentDate)) {
            throw new AppointmentOutsideShiftException(
                    "Дата записи не совпадает с датой смены"
            );
        }

        this.schedule = schedule;
        this.workplaceId = schedule.getWorkplaceId();
        this.shiftStartTime = schedule.getStartTime();
    }
}
