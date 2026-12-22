package com.example.beautysalon.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class ScheduleKey {

    private final Integer workstationNumber;
    private final LocalDate workDate;
    private final LocalTime startTime;

    public ScheduleKey(
            Integer workstationNumber,
            LocalDate workDate,
            LocalTime startTime
    ) {
        this.workstationNumber = workstationNumber;
        this.workDate = workDate;
        this.startTime = startTime;
    }

    public Integer getWorkstationNumber() {
        return workstationNumber;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof ScheduleKey other)) {
            return false;
        }

        return Objects.equals(workstationNumber, other.workstationNumber)
                && Objects.equals(workDate, other.workDate)
                && Objects.equals(startTime, other.startTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                workstationNumber,
                workDate,
                startTime
        );
    }
}
