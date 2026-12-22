package com.example.beautysalon.service;

import com.example.beautysalon.model.*;
import com.example.beautysalon.security.AccessManager;
import com.example.beautysalon.storage.BeautySalonStorage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SalonServiceTest {

    private BeautySalonStorage storage;
    private SalonService salonService;

    private Admin admin;
    private Client client;
    private Employee employee;
    private Service service;

    @BeforeEach
    void setUp() {

        storage = new BeautySalonStorage();

        salonService = new SalonService(
                storage,
                new AccessManager()
        );

        admin = new Admin(
                "Елена", "Смирнова", null,
                "+79995556677"
        );

        client = new Client(
                "Анна", "Иванова", null,
                "+79991234567",
                "anna@mail.ru",
                LocalDate.of(2026, 10, 14)
        );

        employee = new Employee(
                101,
                "Мария", "Петрова", null,
                "+79991112233",
                "Мастер маникюра",
                LocalDate.of(2024, 5, 15), EmployeeStatus.WORKING
        );

        service = new Service(
                "Маникюр",
                "Ногтевой сервис",
                "Маникюр с покрытием",
                90,
                new BigDecimal("1500.00")
        );
    }

    @Test
    void adminCanAddEmployee() {
        salonService.addEmployee(admin, employee);

        assertSame(
                employee,
                storage.findEmployeeByNumber(101)
        );
    }

    @Test
    void clientCannotAddEmployee() {

        assertThrows(
                SecurityException.class,
                () -> salonService.addEmployee(client, employee)
        );

        assertNull(storage.findEmployeeByNumber(101));
    }

    @Test
    void adminCanRemoveEmployee() {
        salonService.addEmployee(admin, employee);

        salonService.removeEmployee(admin, 101);

        assertNull(storage.findEmployeeByNumber(101));
    }

    @Test
    void clientCannotRemoveEmployee() {
        salonService.addEmployee(admin, employee);

        assertThrows(
                SecurityException.class,
                () -> salonService.removeEmployee(client, 101)
        );

        assertSame(
                employee,
                storage.findEmployeeByNumber(101)
        );
    }

    @Test
    void adminCanAddService() {
        salonService.addService(admin, service);

        assertSame(
                service,
                storage.findServiceByName("Маникюр")
        );
    }

    @Test
    void clientCannotAddService() {
        assertThrows(
                SecurityException.class,
                () -> salonService.addService(client, service)
        );

        assertTrue(storage.getAllServices().isEmpty());
    }

    @Test
    void clientCanViewServices() {
        salonService.addService(admin, service);

        assertEquals(
                1,
                salonService.viewServices(client).size()
        );
    }

    @Test
    void clientCannotViewSchedules() {
        assertThrows(
                SecurityException.class,
                () -> salonService.viewSchedules(client)
        );
    }
}
