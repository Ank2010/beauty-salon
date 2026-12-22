package com.example.beautysalon.model;

public enum PaymentStatus {
    UNPAID("Не оплачено"),
    PAID("Оплачено"),
    REFUNDED("Возврат");

    private final String databaseValue;
    PaymentStatus(String databaseValue) { this.databaseValue = databaseValue; }
    public String getDatabaseValue() { return databaseValue; }
}
