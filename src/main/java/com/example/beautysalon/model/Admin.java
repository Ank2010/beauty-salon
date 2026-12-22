package com.example.beautysalon.model;

// Администратор нужен для проверки прав, отдельной таблицы в ER-модели нет.
public class Admin extends User {
    public Admin(String firstName, String lastName, String patronymic, String phone) {
        super(firstName, lastName, patronymic, phone, UserRole.ADMIN);
    }
}
