
package com.example.beautysalon.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

@Embeddable
public class ScheduleKey implements Serializable {

    @Column(name = "workplace_id", nullable = false)
    private Integer workplaceId;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    protected ScheduleKey() {
        // Конструктор для JPA
    }

    public ScheduleKey(Integer workplaceId,
                       LocalDate workDate,
                       LocalTime startTime) {

        if (workplaceId == null
                || workDate == null
                || startTime == null) {
            throw new IllegalArgumentException(
                    "Все части ключа расписания обязательны"
            );
        }

        this.workplaceId = workplaceId;
        this.workDate = workDate;
        this.startTime = startTime;
    }

    public Integer getWorkplaceId() {
        return workplaceId;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof ScheduleKey other)) return false;

        return Objects.equals(workplaceId, other.workplaceId)
                && Objects.equals(workDate, other.workDate)
                && Objects.equals(startTime, other.startTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(workplaceId, workDate, startTime);
    }
}
