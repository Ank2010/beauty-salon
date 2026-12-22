package com.example.beautysalon.storage;

import java.util.List;

import com.example.beautysalon.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class BeautySalonStorageTest {

    private BeautySalonStorage storage;

    private Client client;
    private Employee employee;
    private Service service;
    private Appointment appointment;
    private Schedule schedule;
    private Payment payment;

    @BeforeEach
    void setUp() {

        storage = new BeautySalonStorage();

        client = new Client(
                "Анна Иванова",
                "+79991234567",
                "anna@mail.ru",
                LocalDate.of(2026, 10, 14)
        );

        employee = new Employee(
                101L,
                "Мария Петрова",
                "+79991112233",
                "Мастер маникюра",
                LocalDate.of(2024, 5, 15)
        );

        service = new Service(
                "Маникюр с покрытием",
                "Ногтевой сервис",
                "Маникюр с гель-лаком",
                90,
                new BigDecimal("1500.00")
        );

        appointment = new Appointment(
                1L,
                LocalDateTime.of(2026, 10, 15, 14, 30),
                "Запись на маникюр",
                "Первое посещение",
                "Запланирована",
                client,
                employee,
                service
        );

        schedule = new Schedule(
                2,
                LocalDate.of(2026, 10, 15),
                LocalTime.of(9, 0),
                LocalTime.of(18, 0),
                "Рабочий день",
                employee
        );

        payment = new Payment(
                1L,
                new BigDecimal("1500.00"),
                LocalDate.of(2026, 10, 15),
                "Банковская карта",
                "Оплачено",
                appointment
        );
    }

    private void addAppointmentDependencies() {
        storage.addClient(client);
        storage.addEmployee(employee);
        storage.addService(service);
    }

    private void addAppointment() {
        addAppointmentDependencies();
        storage.addAppointment(appointment);
    }

    // ==================== КЛИЕНТЫ ====================

    @Test
    void shouldAddClient() {
        storage.addClient(client);

        assertSame(
                client,
                storage.findClientByPhone(client.getPhone())
        );
    }

    @Test
    void shouldReturnNullWhenClientNotFound() {
        assertNull(
                storage.findClientByPhone("+79990000000")
        );
    }

    @Test
    void shouldRemoveClient() {
        storage.addClient(client);

        assertTrue(storage.removeClient(client.getPhone()));

        assertNull(
                storage.findClientByPhone(client.getPhone())
        );
    }

    @Test
    void shouldNotRemoveUnknownClient() {
        assertFalse(
                storage.removeClient("+79990000000")
        );
    }

    @Test
    void shouldRejectDuplicateClient() {
        storage.addClient(client);

        assertThrows(
                IllegalArgumentException.class,
                () -> storage.addClient(client)
        );
    }

    @Test
    void shouldNotRemoveClientWithAppointment() {
        addAppointment();

        assertThrows(
                IllegalStateException.class,
                () -> storage.removeClient(client.getPhone())
        );

        assertSame(
                client,
                storage.findClientByPhone(client.getPhone())
        );
    }

    @Test
    void shouldReturnAllClients() {
        storage.addClient(client);

        assertEquals(1, storage.getAllClients().size());

        assertTrue(
                storage.getAllClients().contains(client)
        );
    }

    // ==================== СОТРУДНИКИ ====================

    @Test
    void shouldAddEmployee() {
        storage.addEmployee(employee);

        assertSame(
                employee,
                storage.findEmployeeByNumber(101L)
        );
    }

    @Test
    void shouldRemoveEmployee() {
        storage.addEmployee(employee);

        assertTrue(storage.removeEmployee(101L));

        assertNull(storage.findEmployeeByNumber(101L));
    }

    @Test
    void shouldRejectDuplicateEmployee() {
        storage.addEmployee(employee);

        assertThrows(
                IllegalArgumentException.class,
                () -> storage.addEmployee(employee)
        );
    }

    @Test
    void shouldNotRemoveEmployeeWithAppointment() {
        addAppointment();

        assertThrows(
                IllegalStateException.class,
                () -> storage.removeEmployee(101L)
        );

        assertSame(
                employee,
                storage.findEmployeeByNumber(101L)
        );
    }

    @Test
    void shouldReturnAllEmployees() {
        storage.addEmployee(employee);

        assertEquals(1, storage.getAllEmployees().size());
    }

    // ==================== УСЛУГИ ====================

    @Test
    void shouldAddService() {
        storage.addService(service);

        assertSame(
                service,
                storage.findServiceByName("Маникюр с покрытием")
        );
    }

    @Test
    void shouldRemoveService() {
        storage.addService(service);

        assertTrue(
                storage.removeService("Маникюр с покрытием")
        );

        assertNull(
                storage.findServiceByName("Маникюр с покрытием")
        );
    }

    @Test
    void shouldRejectDuplicateService() {
        storage.addService(service);

        assertThrows(
                IllegalArgumentException.class,
                () -> storage.addService(service)
        );
    }

    @Test
    void shouldNotRemoveServiceWithAppointment() {
        addAppointment();

        assertThrows(
                IllegalStateException.class,
                () -> storage.removeService(service.getName())
        );

        assertSame(
                service,
                storage.findServiceByName(service.getName())
        );
    }

    @Test
    void shouldReturnAllServices() {
        storage.addService(service);

        assertEquals(1, storage.getAllServices().size());
    }

    // ==================== ЗАПИСИ ====================

    @Test
    void shouldAddAppointment() {
        addAppointment();

        assertSame(
                appointment,
                storage.findAppointmentById(1L)
        );
    }

    @Test
    void shouldRemoveAppointmentWithoutPayment() {
        addAppointment();

        assertTrue(storage.removeAppointment(1L));

        assertNull(storage.findAppointmentById(1L));
    }

    @Test
    void shouldRejectDuplicateAppointment() {
        addAppointment();

        assertThrows(
                IllegalArgumentException.class,
                () -> storage.addAppointment(appointment)
        );
    }

    @Test
    void shouldRejectAppointmentWithoutRegisteredClient() {
        storage.addEmployee(employee);
        storage.addService(service);

        assertThrows(
                IllegalArgumentException.class,
                () -> storage.addAppointment(appointment)
        );
    }

    @Test
    void shouldNotRemovePaidAppointment() {
        addAppointment();
        storage.addPayment(payment);

        assertThrows(
                IllegalStateException.class,
                () -> storage.removeAppointment(1L)
        );

        assertSame(
                appointment,
                storage.findAppointmentById(1L)
        );
    }

    @Test
    void shouldReturnAllAppointments() {
        addAppointment();

        assertEquals(1, storage.getAllAppointments().size());
    }

    // ==================== РАСПИСАНИЕ ====================

    @Test
    void shouldAddSchedule() {
        storage.addEmployee(employee);
        storage.addSchedule(schedule);

        ScheduleKey key = new ScheduleKey(
                2,
                LocalDate.of(2026, 10, 15),
                LocalTime.of(9, 0)
        );

        assertSame(
                schedule,
                storage.findScheduleByKey(key)
        );
    }

    @Test
    void shouldRemoveSchedule() {
        storage.addEmployee(employee);
        storage.addSchedule(schedule);

        ScheduleKey key = new ScheduleKey(
                2,
                LocalDate.of(2026, 10, 15),
                LocalTime.of(9, 0)
        );

        assertTrue(storage.removeSchedule(key));

        assertNull(storage.findScheduleByKey(key));
    }

    @Test
    void shouldRejectDuplicateSchedule() {
        storage.addEmployee(employee);
        storage.addSchedule(schedule);

        assertThrows(
                IllegalArgumentException.class,
                () -> storage.addSchedule(schedule)
        );
    }

    @Test
    void shouldReturnAllSchedules() {
        storage.addEmployee(employee);
        storage.addSchedule(schedule);

        assertEquals(1, storage.getAllSchedules().size());
    }

    // ==================== ОПЛАТЫ ====================

    @Test
    void shouldAddPayment() {
        addAppointment();
        storage.addPayment(payment);

        assertSame(
                payment,
                storage.findPaymentById(1L)
        );
    }

    @Test
    void shouldRemovePayment() {
        addAppointment();
        storage.addPayment(payment);

        assertTrue(storage.removePayment(1L));

        assertNull(storage.findPaymentById(1L));
    }

    @Test
    void shouldRejectDuplicatePaymentId() {
        addAppointment();
        storage.addPayment(payment);

        assertThrows(
                IllegalArgumentException.class,
                () -> storage.addPayment(payment)
        );
    }

    @Test
    void shouldRejectSecondPaymentForSameAppointment() {
        addAppointment();
        storage.addPayment(payment);

        Payment secondPayment = new Payment(
                2L,
                new BigDecimal("1500.00"),
                LocalDate.of(2026, 10, 15),
                "Наличные",
                "Оплачено",
                appointment
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> storage.addPayment(secondPayment)
        );
    }

    @Test
    void shouldRejectPaymentWithoutRegisteredAppointment() {
        assertThrows(
                IllegalArgumentException.class,
                () -> storage.addPayment(payment)
        );
    }

    @Test
    void shouldReturnAllPayments() {
        addAppointment();
        storage.addPayment(payment);

        assertEquals(1, storage.getAllPayments().size());
    }

    @Test
    void findClientsByNameReturnsMatchingClient() {

        storage.addClient(client);

        List<Client> result =
                storage.findClientsByName("Анна");

        assertEquals(1, result.size());
        assertSame(client, result.get(0));
    }

    @Test
    void findClientsByNameIgnoresCase() {

        storage.addClient(client);

        List<Client> result =
                storage.findClientsByName("АННА");

        assertEquals(1, result.size());
    }

    @Test
    void findClientsByNameReturnsEmptyList() {

        storage.addClient(client);

        List<Client> result =
                storage.findClientsByName("Несуществующее имя");

        assertTrue(result.isEmpty());
    }

    @Test
    void findClientsByNameRejectsBlankText() {

        assertThrows(
                IllegalArgumentException.class,
                () -> storage.findClientsByName("   ")
        );
    }
}
