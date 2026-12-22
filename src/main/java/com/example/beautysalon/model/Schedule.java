package com.example.beautysalon.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Schedule {

    private Integer workstationNumber;
    private LocalDate workDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String workdayStatus;

    private Employee employee;

    public Schedule(Integer workstationNumber,
                    LocalDate workDate,
                    LocalTime startTime,
                    LocalTime endTime,
                    String workdayStatus,
                    Employee employee) {

        this.workstationNumber = workstationNumber;
        this.workDate = workDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.workdayStatus = workdayStatus;
        this.employee = employee;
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

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getWorkdayStatus() {
        return workdayStatus;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public void setWorkdayStatus(String workdayStatus) {
        this.workdayStatus = workdayStatus;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    @Override
    public String toString() {
        return "Schedule{" +
                "workstationNumber=" + workstationNumber +
                ", workDate=" + workDate +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", workdayStatus='" + workdayStatus + '\'' +
                ", employee=" + employee.getName() +
                '}';
    }
}
