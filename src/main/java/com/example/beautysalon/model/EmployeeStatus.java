package com.example.beautysalon.model;

public enum EmployeeStatus {
    WORKING("Работает"),
    DISMISSED("Уволен"),
    ON_VACATION("В отпуске"),
    ON_SICK_LEAVE("На больничном");

    private final String databaseValue;
    EmployeeStatus(String databaseValue) { this.databaseValue = databaseValue; }
    public String getDatabaseValue() { return databaseValue; }
}
