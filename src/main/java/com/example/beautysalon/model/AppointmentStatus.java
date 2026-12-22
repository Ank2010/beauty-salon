package com.example.beautysalon.model;

public enum AppointmentStatus {
    UNCONFIRMED("Не подтверждена"),
    CONFIRMED("Подтверждена"),
    CANCELLED("Отменена"),
    COMPLETED("Завершена");

    private final String databaseValue;
    AppointmentStatus(String databaseValue) { this.databaseValue = databaseValue; }
    public String getDatabaseValue() { return databaseValue; }
}
