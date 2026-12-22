package com.example.beautysalon;

import com.example.beautysalon.model.*;
import com.example.beautysalon.security.AccessManager;

import java.time.LocalDate;

public class AccessDemo {

    public static void main(String[] args) {

        Admin admin = new Admin(
                "Елена", "Смирнова", null,
                "+79995556677"
        );

        Employee employee = new Employee(
                101,
                "Мария", "Петрова", null,
                "+79991112233",
                "Мастер маникюра",
                LocalDate.of(2024, 5, 15), EmployeeStatus.WORKING);

        Client client = new Client(
                "Анна", "Иванова", null,
                "+79991234567",
                "anna@mail.ru",
                LocalDate.of(2026, 10, 14)
        );

        AccessManager access = new AccessManager();

        System.out.println("    Администратор    ");
        System.out.println(
                "Управление сотрудниками: "
                        + access.canManageEmployees(admin)
        );

        System.out.println("    Сотрудник    ");
        System.out.println(
                "Просмотр расписания: "
                        + access.canViewSchedule(employee)
        );

        System.out.println("    Клиент    ");
        System.out.println(
                "Просмотр услуг: "
                        + access.canViewServices(client)
        );

        System.out.println(
                "Управление сотрудниками: "
                        + access.canManageEmployees(client)
        );

        try {
            access.requireAdmin(client);
        } catch (SecurityException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}