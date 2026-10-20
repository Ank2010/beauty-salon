package com.example.beautysalon;

import com.example.beautysalon.model.ScheduleKey;
import com.example.beautysalon.storage.BeautySalonStorage;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import com.example.beautysalon.model.*;

import java.time.LocalDate;

public class ModelDemo {

    public static void main(String[] args) {

        Client client = new Client(
                "Анна Иванова",
                "+79991234567",
                "anna@mail.ru",
                LocalDate.of(2026, 10, 13)
        );

        Employee employee = new Employee(
                101L,
                "Мария Петрова",
                "+79991112233",
                "Мастер маникюра",
                LocalDate.of(2024, 5, 15)
        );

        Admin admin = new Admin(
                "Елена Смирнова",
                "+79995556677"
        );

        Service service = new Service(
                "Маникюр с покрытием",
                "Ногтевой сервис",
                "Маникюр с нанесением гель-лака",
                90,
                new BigDecimal("1500.00")
        );

        Appointment appointment = new Appointment(
                1L,
                LocalDateTime.of(2026, 10, 15, 14, 30),
                "Запись на маникюр",
                "Первое посещение",
                "Запланирована",
                client,
                employee,
                service
        );

        Schedule schedule = new Schedule(
                2,
                LocalDate.of(2026, 10, 15),
                LocalTime.of(9, 0),
                LocalTime.of(18, 0),
                "Рабочий день",
                employee
        );

        Payment payment = new Payment(
                1L,
                new BigDecimal("1500.00"),
                LocalDate.of(2026, 10, 15),
                "Банковская карта",
                "Оплачено",
                appointment
        );

        System.out.println(client);
        System.out.println(employee);
        System.out.println(admin);
        System.out.println(service);
        System.out.println(appointment);
        System.out.println(schedule);
        System.out.println(payment);

        BeautySalonStorage storage = new BeautySalonStorage();

        storage.addClient(client);

        Client secondClient = new Client(
                "Ольга Соколова",
                "+79998887766",
                "olga@mail.ru",
                LocalDate.of(2026, 10, 14)
        );

        storage.addClient(secondClient);

        System.out.println("Все клиенты:");

        for (Client c : storage.getAllClients()) {
            System.out.println(c);
        }

        System.out.println("Поиск клиента:");

        Client foundClient = storage.findClientByPhone("+79998887766");

        System.out.println(foundClient);

        System.out.println("Удаление клиента:");

        boolean removed = storage.removeClient("+79998887766");

        System.out.println("Удалён: " + removed);

        System.out.println("Клиенты после удаления:");

        for (Client c : storage.getAllClients()) {
            System.out.println(c);
        }

        System.out.println("Проверка повторного добавления:");

        try {
            storage.addClient(client);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
        System.out.println("    Работа с сотрудниками    ");


        storage.addEmployee(employee);


        Employee secondEmployee = new Employee(
                102L,
                "Ольга Иванова",
                "+79993334455",
                "Парикмахер",
                LocalDate.of(2025, 3, 10)
        );


        storage.addEmployee(secondEmployee);


        System.out.println("Все сотрудники:");

        for (Employee e : storage.getAllEmployees()) {
            System.out.println(e);
        }


        System.out.println("Поиск сотрудника № 102:");

        Employee foundEmployee = storage.findEmployeeByNumber(102L);

        System.out.println(foundEmployee);


        System.out.println("Удаление сотрудника № 102:");

        boolean removedEmployee = storage.removeEmployee(102L);

        System.out.println("Удалён: " + removedEmployee);


        System.out.println("Сотрудники после удаления:");

        for (Employee e : storage.getAllEmployees()) {
            System.out.println(e);
        }

        System.out.println("    Работа с услугами    ");

        storage.addService(service);

        Service secondService = new Service(
                "Стрижка женская",
                "Парикмахерские услуги",
                "Стрижка и укладка волос",
                60,
                new BigDecimal("2000.00")
        );

        storage.addService(secondService);

        System.out.println("Все услуги:");

        for (Service s : storage.getAllServices()) {
            System.out.println(s);
        }

        System.out.println("Поиск услуги:");

        Service foundService =
                storage.findServiceByName("Стрижка женская");

        System.out.println(foundService);

        System.out.println("Удаление услуги:");

        boolean serviceRemoved =
                storage.removeService("Стрижка женская");

        System.out.println("Удалена: " + serviceRemoved);

        System.out.println("Услуги после удаления:");

        for (Service s : storage.getAllServices()) {
            System.out.println(s);
        }

        System.out.println("    Работа с записями    ");


        storage.addAppointment(appointment);


        Appointment secondAppointment = new Appointment(
                2L,
                LocalDateTime.of(2026, 10, 16, 11, 0),
                "Запись на маникюр",
                "Повторное посещение",
                "Запланирована",
                client,
                employee,
                service
        );


        storage.addAppointment(secondAppointment);


        System.out.println("Все записи:");

        for (Appointment a : storage.getAllAppointments()) {
            System.out.println(a);
        }


        System.out.println("Поиск записи № 2:");

        Appointment foundAppointment =
                storage.findAppointmentById(2L);

        System.out.println(foundAppointment);


        System.out.println("Удаление записи № 2:");

        boolean removedAppointment =
                storage.removeAppointment(2L);

        System.out.println("Удалена: " + removedAppointment);


        System.out.println("Записи после удаления:");

        for (Appointment a : storage.getAllAppointments()) {
            System.out.println(a);
        }

        System.out.println("    Работа с расписанием    ");


        storage.addSchedule(schedule);


        Schedule secondSchedule = new Schedule(
                3,
                LocalDate.of(2026, 10, 15),
                LocalTime.of(10, 0),
                LocalTime.of(19, 0),
                "Рабочий день",
                employee
        );


        storage.addSchedule(secondSchedule);


        System.out.println("Все расписания:");

        for (Schedule s : storage.getAllSchedules()) {
            System.out.println(s);
        }


        ScheduleKey key = new ScheduleKey(
                3,
                LocalDate.of(2026, 10, 15),
                LocalTime.of(10, 0)
        );


        System.out.println("Поиск расписания:");

        Schedule foundSchedule = storage.findScheduleByKey(key);

        System.out.println(foundSchedule);


        System.out.println("Удаление расписания:");

        boolean removedSchedule = storage.removeSchedule(key);

        System.out.println("Удалено: " + removedSchedule);


        System.out.println("Расписания после удаления:");

        for (Schedule s : storage.getAllSchedules()) {
            System.out.println(s);
        }

        System.out.println("    Работа с оплатами    ");


        storage.addPayment(payment);


        Payment secondPayment = new Payment(
                2L,
                new BigDecimal("2000.00"),
                LocalDate.of(2026, 10, 16),
                "Наличные",
                "Оплачено",
                secondAppointment
        );


        storage.addAppointment(secondAppointment);
        storage.addPayment(secondPayment);


        System.out.println("Все оплаты:");

        for (Payment p : storage.getAllPayments()) {
            System.out.println(p);
        }

        System.out.println("Поиск оплаты № 2:");

        Payment foundPayment = storage.findPaymentById(2L);

        System.out.println(foundPayment);


        System.out.println("Удаление оплаты № 2:");

        boolean removedPayment = storage.removePayment(2L);

        System.out.println("Удалена: " + removedPayment);


        System.out.println("Оплаты после удаления:");

        for (Payment p : storage.getAllPayments()) {
            System.out.println(p);
        }

        System.out.println("    Проверка некорректной записи    ");

        Client unknownClient = new Client(
                "Новый клиент",
                "+79990000000",
                "new@mail.ru",
                LocalDate.of(2026, 10, 14)
        );

        Appointment invalidAppointment = new Appointment(
                3L,
                LocalDateTime.of(2026, 10, 17, 12, 0),
                "Запись на маникюр",
                "",
                "Запланирована",
                unknownClient,
                employee,
                service
        );

        try {
            storage.addAppointment(invalidAppointment);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("    Проверка повторной оплаты    ");

        Payment duplicatePayment = new Payment(
                3L,
                new BigDecimal("1500.00"),
                LocalDate.of(2026, 10, 15),
                "Наличные",
                "Оплачено",
                appointment
        );

        try {
            storage.addPayment(duplicatePayment);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("    Проверка удаления клиента    ");

        try {
            storage.removeClient(client.getPhone());
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("Клиент после попытки удаления:");

        System.out.println(
                storage.findClientByPhone(client.getPhone())
        );

        System.out.println("    Проверка удаления сотрудника    ");

        try {
            storage.removeEmployee(employee.getEmployeeNumber());
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("Сотрудник после попытки удаления:");

        System.out.println(
                storage.findEmployeeByNumber(employee.getEmployeeNumber())
        );


        System.out.println("    Проверка удаления услуги    ");

        try {
            storage.removeService(service.getName());
        } catch (IllegalStateException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("Услуга после попытки удаления:");

        System.out.println(
                storage.findServiceByName(service.getName())
        );

    }


}
