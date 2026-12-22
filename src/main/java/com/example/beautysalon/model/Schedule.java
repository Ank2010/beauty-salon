
package com.example.beautysalon.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "schedules")
public class Schedule {

    @EmbeddedId
    private ScheduleKey key;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    protected Schedule() {
        // Конструктор для JPA
    }

    public Schedule(Integer workplaceId, LocalDate workDate,
                    LocalTime startTime, LocalTime endTime,
                    Employee employee) {

        this.key = new ScheduleKey(
                workplaceId, workDate, startTime
        );

        setEndTime(endTime);
        setEmployee(employee);
    }

    public ScheduleKey getKey() {
        return key;
    }

    @Transient
    public Integer getWorkplaceId() {
        return key.getWorkplaceId();
    }

    @Transient
    public LocalDate getWorkDate() {
        return key.getWorkDate();
    }

    @Transient
    public LocalTime getStartTime() {
        return key.getStartTime();
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEndTime(LocalTime endTime) {
        if (endTime == null || !endTime.isAfter(getStartTime())) {
            throw new IllegalArgumentException(
                    "Конец смены должен быть позже начала"
            );
        }

        this.endTime = endTime;
    }

    public void setEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException(
                    "Сотрудник обязателен"
            );
        }

        this.employee = employee;
    }
}
