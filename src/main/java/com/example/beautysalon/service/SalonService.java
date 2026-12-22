package com.example.beautysalon.service;

import com.example.beautysalon.model.*;
import com.example.beautysalon.security.AccessManager;
import com.example.beautysalon.storage.BeautySalonStorage;

import java.util.List;

public class SalonService {

    private final BeautySalonStorage storage;
    private final AccessManager accessManager;

    public SalonService(
            BeautySalonStorage storage,
            AccessManager accessManager
    ) {
        this.storage = storage;
        this.accessManager = accessManager;
    }

    public void addEmployee(User user, Employee employee) {
        accessManager.requireAdmin(user);
        storage.addEmployee(employee);
    }

    public void removeEmployee(User user, Integer employeeNumber) {
        accessManager.requireAdmin(user);
        storage.removeEmployee(employeeNumber);
    }

    public void addService(User user, Service service) {
        accessManager.requireAdmin(user);
        storage.addService(service);
    }

    public void removeService(User user, String serviceName) {
        accessManager.requireAdmin(user);
        storage.removeService(serviceName);
    }

    public List<Service> viewServices(User user) {

        if (!accessManager.canViewServices(user)) {
            throw new SecurityException(
                    "Доступ к услугам запрещён"
            );
        }

        return storage.getAllServices();
    }

    public List<Schedule> viewSchedules(User user) {

        if (!accessManager.canViewSchedule(user)) {
            throw new SecurityException(
                    "Доступ к расписанию запрещён"
            );
        }

        return storage.getAllSchedules();
    }
}