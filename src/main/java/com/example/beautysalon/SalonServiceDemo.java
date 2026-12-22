package com.example.beautysalon;

import com.example.beautysalon.model.*;
import com.example.beautysalon.security.AccessManager;
import com.example.beautysalon.service.SalonService;
import com.example.beautysalon.storage.BeautySalonStorage;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SalonServiceDemo {

    public static void main(String[] args) {

        BeautySalonStorage storage = new BeautySalonStorage();
        AccessManager accessManager = new AccessManager();

        SalonService salonService =
                new SalonService(storage, accessManager);

        Admin admin = new Admin(
                "Елена", "Смирнова", null,
                "+79995556677"
        );

        Client client = new Client(
                "Анна", "Иванова", null,
                "+79991234567",
                "anna@mail.ru",
                LocalDate.of(2026, 10, 14)
        );

        Employee employee = new Employee(
                101,
                "Мария", "Петрова", null,
                "+79991112233",
                "Мастер маникюра",
                LocalDate.of(2024, 5, 15), EmployeeStatus.WORKING);

        Service service = new Service(
                "Маникюр с покрытием",
                "Ногтевой сервис",
                "Маникюр с гель-лаком",
                90,
                new BigDecimal("1500.00")
        );

        System.out.println("    Администратор    ");

        salonService.addEmployee(admin, employee);
        salonService.addService(admin, service);

        System.out.println("Сотрудник успешно добавлен");
        System.out.println("Услуга успешно добавлена");

        System.out.println("\n    Клиент    ");

        System.out.println(
                "Доступные услуги: "
                        + salonService.viewServices(client)
        );

        try {
            salonService.removeEmployee(client, 101);
        } catch (SecurityException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("\n    Проверка сохранности данных    ");

        System.out.println(
                "Сотрудник после попытки удаления: "
                        + storage.findEmployeeByNumber(101)
        );
    }
}
