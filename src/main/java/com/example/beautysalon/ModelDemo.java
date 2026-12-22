package com.example.beautysalon;

import com.example.beautysalon.model.*;
import com.example.beautysalon.storage.BeautySalonStorage;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class ModelDemo {
    public static void main(String[] args) {
        BeautySalonStorage storage = new BeautySalonStorage();
        Client client = new Client("Анна", "Иванова", "Сергеевна", "+79991234567",
                "anna@mail.ru", LocalDate.of(2026, 10, 13));
        Employee employee = new Employee(101, "Мария", "Петрова", "Алексеевна",
                "+79991112233", "Мастер маникюра", LocalDate.of(2024, 5, 15),
                EmployeeStatus.WORKING);
        Admin admin = new Admin("Елена", "Смирнова", null, "+79995556677");
        Service service = new Service("Маникюр с покрытием", "Ногтевой сервис",
                "Маникюр с гель-лаком", 90, new BigDecimal("1500.00"));
        Schedule schedule = new Schedule(2, LocalDate.of(2026, 10, 15),
                LocalTime.of(9, 0), LocalTime.of(18, 0), employee);
        Appointment appointment = new Appointment(1, LocalDate.of(2026, 10, 15),
                LocalTime.of(14, 30), "Первое посещение", AppointmentStatus.UNCONFIRMED,
                client, service, schedule);
        Payment payment = new Payment(1, new BigDecimal("1500.00"),
                LocalDate.of(2026, 10, 15), PaymentMethod.BANK_CARD,
                PaymentStatus.PAID, appointment);

        storage.addClient(client);
        storage.addEmployee(employee);
        storage.addService(service);
        storage.addSchedule(schedule);
        storage.addAppointment(appointment);
        storage.addPayment(payment);
        System.out.println("Администратор: " + admin.getName());
        System.out.println("Клиент: " + client.getName());
        System.out.println("Сотрудник: " + appointment.getEmployee().getName());
        System.out.println("Услуга: " + service.getName());
        System.out.println("Смена: " + schedule.getKey());
        System.out.println("Записей: " + storage.getAllAppointments().size());
        System.out.println("Оплат: " + storage.getAllPayments().size());
        System.out.println("Поиск клиента: " + storage.findClientsByName("анна").size());

        try {
            storage.addPayment(new Payment(2, new BigDecimal("1500.00"),
                    LocalDate.of(2026, 10, 15), PaymentMethod.CASH,
                    PaymentStatus.PAID, appointment));
        } catch (IllegalArgumentException ex) {
            System.out.println("Повторная оплата отклонена: " + ex.getMessage());
        }
        try {
            storage.removeClient(client.getPhone());
        } catch (IllegalStateException ex) {
            System.out.println("Удаление клиента отклонено: " + ex.getMessage());
        }
    }
}
