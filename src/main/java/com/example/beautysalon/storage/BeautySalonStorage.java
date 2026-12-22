package com.example.beautysalon.storage;

import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

import com.example.beautysalon.model.Payment;
import com.example.beautysalon.model.Schedule;
import com.example.beautysalon.model.ScheduleKey;
import com.example.beautysalon.model.Appointment;
import com.example.beautysalon.model.Service;
import com.example.beautysalon.model.Employee;
import java.util.HashMap;
import java.util.Map;

import com.example.beautysalon.model.Client;

import java.util.ArrayList;
import java.util.List;

public class BeautySalonStorage
        implements ClientStorage,
        EmployeeStorage,
        ServiceStorage,
        AppointmentStorage,
        ScheduleStorage,
        PaymentStorage {


    private final Map<String, Client> clients = new HashMap<>();
    private final Map<Long, Employee> employees = new HashMap<>();
    private final Map<String, Service> services = new HashMap<>();
    private final Map<Long, Appointment> appointments = new HashMap<>();
    private final Map<ScheduleKey, Schedule> schedules = new HashMap<>();
    private final Map<Long, Payment> payments = new HashMap<>();

    @Override
    public void addClient(Client client) {

        if (client == null) {
            throw new IllegalArgumentException(
                    "Клиент не может быть null"
            );
        }

        String phone = client.getPhone();

        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException(
                    "Телефон клиента не может быть пустым"
            );
        }

        if (clients.containsKey(phone)) {
            throw new IllegalArgumentException(
                    "Клиент с таким телефоном уже существует"
            );
        }

        clients.put(phone, client);
    }

    @Override
    public Client findClientByPhone(String phone) {
        return clients.get(phone);
    }

    @Override
    public boolean removeClient(String phone) {

        Client client = clients.get(phone);

        if (client == null) {
            return false;
        }

        for (Appointment appointment : appointments.values()) {

            if (appointment.getClient() == client) {
                throw new IllegalStateException(
                        "Нельзя удалить клиента: у него есть записи"
                );
            }
        }

        clients.remove(phone);

        return true;
    }

    @Override
    public List<Client> getAllClients() {
        return new ArrayList<>(clients.values());
    }

    @Override
    public void addEmployee(Employee employee) {

        if (employee == null) {
            throw new IllegalArgumentException(
                    "Сотрудник не может быть null"
            );
        }

        Long number = employee.getEmployeeNumber();

        if (number == null) {
            throw new IllegalArgumentException(
                    "Табельный номер не может быть null"
            );
        }

        if (employees.containsKey(number)) {
            throw new IllegalArgumentException(
                    "Сотрудник с таким табельным номером уже существует"
            );
        }

        employees.put(number, employee);
    }

    @Override
    public Employee findEmployeeByNumber(Long number) {
        return employees.get(number);
    }

    @Override
    public boolean removeEmployee(Long number) {

        Employee employee = employees.get(number);

        if (employee == null) {
            return false;
        }

        for (Appointment appointment : appointments.values()) {

            if (appointment.getEmployee() == employee) {
                throw new IllegalStateException(
                        "Нельзя удалить сотрудника: у него есть записи"
                );
            }
        }

        employees.remove(number);

        return true;
    }

    @Override
    public List<Employee> getAllEmployees() {
        return new ArrayList<>(employees.values());
    }

    @Override
    public void addService(Service service) {

        if (service == null) {
            throw new IllegalArgumentException(
                    "Услуга не может быть null"
            );
        }

        String name = service.getName();

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Название услуги не может быть пустым"
            );
        }

        if (services.containsKey(name)) {
            throw new IllegalArgumentException(
                    "Услуга с таким названием уже существует"
            );
        }

        services.put(name, service);
    }

    @Override
    public Service findServiceByName(String name) {
        return services.get(name);
    }

    @Override
    public boolean removeService(String name) {

        Service service = services.get(name);

        if (service == null) {
            return false;
        }

        for (Appointment appointment : appointments.values()) {

            if (appointment.getService() == service) {
                throw new IllegalStateException(
                        "Нельзя удалить услугу: на неё есть записи"
                );
            }
        }

        services.remove(name);

        return true;
    }

    @Override
    public List<Service> getAllServices() {
        return new ArrayList<>(services.values());
    }

    @Override
    public void addAppointment(Appointment appointment) {

        if (appointment == null) {
            throw new IllegalArgumentException(
                    "Запись не может быть null"
            );
        }

        Long id = appointment.getId();

        if (id == null) {
            throw new IllegalArgumentException(
                    "Номер записи не может быть null"
            );
        }

        if (appointments.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Запись с таким номером уже существует"
            );
        }

        if (appointment.getClient() == null ||
                appointment.getEmployee() == null ||
                appointment.getService() == null) {
            throw new IllegalArgumentException(
                    "Не указаны клиент, сотрудник или услуга"
            );
        }

        Client client = appointment.getClient();
        Employee employee = appointment.getEmployee();
        Service service = appointment.getService();

        if (clients.get(client.getPhone()) != client) {
            throw new IllegalArgumentException(
                    "Клиент не найден в хранилище"
            );
        }

        if (employees.get(employee.getEmployeeNumber()) != employee) {
            throw new IllegalArgumentException(
                    "Сотрудник не найден в хранилище"
            );
        }

        if (services.get(service.getName()) != service) {
            throw new IllegalArgumentException(
                    "Услуга не найдена в хранилище"
            );
        }

        appointments.put(id, appointment);
    }

    @Override
    public Appointment findAppointmentById(Long id) {
        return appointments.get(id);
    }

    @Override
    public boolean removeAppointment(Long id) {

        Appointment appointment = appointments.get(id);

        if (appointment == null) {
            return false;
        }

        for (Payment payment : payments.values()) {

            if (payment.getAppointment() == appointment) {
                throw new IllegalStateException(
                        "Нельзя удалить запись: для неё существует оплата"
                );
            }
        }

        appointments.remove(id);

        return true;
    }

    @Override
    public List<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments.values());
    }

    @Override
    public void addSchedule(Schedule schedule) {

        if (schedule == null) {
            throw new IllegalArgumentException(
                    "Расписание не может быть null"
            );
        }

        if (schedule.getWorkstationNumber() == null
                || schedule.getWorkDate() == null
                || schedule.getStartTime() == null) {
            throw new IllegalArgumentException(
                    "Поля ключа расписания не могут быть null"
            );
        }

        ScheduleKey key = new ScheduleKey(
                schedule.getWorkstationNumber(),
                schedule.getWorkDate(),
                schedule.getStartTime()
        );

        if (schedules.containsKey(key)) {
            throw new IllegalArgumentException(
                    "Расписание с таким ключом уже существует"
            );
        }

        schedules.put(key, schedule);
    }

    @Override
    public Schedule findScheduleByKey(ScheduleKey key) {
        return schedules.get(key);
    }

    @Override
    public boolean removeSchedule(ScheduleKey key) {
        return schedules.remove(key) != null;
    }

    @Override
    public List<Schedule> getAllSchedules() {
        return new ArrayList<>(schedules.values());
    }

    @Override
    public void addPayment(Payment payment) {

        if (payment == null) {
            throw new IllegalArgumentException(
                    "Оплата не может быть null"
            );
        }

        Long id = payment.getId();

        if (id == null) {
            throw new IllegalArgumentException(
                    "Номер оплаты не может быть null"
            );
        }

        if (payments.containsKey(id)) {
            throw new IllegalArgumentException(
                    "Оплата с таким номером уже существует"
            );
        }

        Appointment appointment = payment.getAppointment();

        if (appointment == null) {
            throw new IllegalArgumentException(
                    "Для оплаты не указана запись"
            );
        }

        if (appointments.get(appointment.getId()) != appointment) {
            throw new IllegalArgumentException(
                    "Запись не найдена в хранилище"
            );
        }

        for (Payment existingPayment : payments.values()) {

            if (existingPayment.getAppointment().getId()
                    .equals(appointment.getId())) {

                throw new IllegalArgumentException(
                        "Для этой записи уже существует оплата"
                );
            }
        }

        payments.put(id, payment);
    }

    @Override
    public Payment findPaymentById(Long id) {
        return payments.get(id);
    }

    @Override
    public boolean removePayment(Long id) {
        return payments.remove(id) != null;
    }

    @Override
    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments.values());
    }

    public List<Client> findClientsByName(String namePart) {

        if (namePart == null || namePart.isBlank()) {
            throw new IllegalArgumentException(
                    "Строка поиска не должна быть пустой"
            );
        }

        List<Client> result = new ArrayList<>();

        String searchText = namePart.toLowerCase(Locale.ROOT);

        for (Client client : clients.values()) {

            String clientName =
                    client.getName().toLowerCase(Locale.ROOT);

            if (clientName.contains(searchText)) {
                result.add(client);
            }
        }

        return result;
    }
}
