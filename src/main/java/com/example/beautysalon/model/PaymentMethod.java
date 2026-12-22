package com.example.beautysalon.model;

public enum PaymentMethod {
    CASH("Наличные"),
    BANK_CARD("Банковская карта"),
    SBP("СБП"),
    GIFT_CERTIFICATE("Подарочный сертификат"),
    MIXED("Смешанная");

    private final String databaseValue;
    PaymentMethod(String databaseValue) { this.databaseValue = databaseValue; }
    public String getDatabaseValue() { return databaseValue; }
}
