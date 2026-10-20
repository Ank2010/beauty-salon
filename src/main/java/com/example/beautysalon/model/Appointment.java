package com.example.beautysalon.model;

import java.time.LocalDateTime;

public class Appointment {

    private Long id;
    private LocalDateTime appointmentDate;
    private String title;
    private String comment;
    private String status;

    private Client client;
    private Employee employee;
    private Service service;

    public Appointment(Long id,
                       LocalDateTime appointmentDate,
                       String title,
                       String comment,
                       String status,
                       Client client,
                       Employee employee,
                       Service service) {

        this.id = id;
        this.appointmentDate = appointmentDate;
        this.title = title;
        this.comment = comment;
        this.status = status;
        this.client = client;
        this.employee = employee;
        this.service = service;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getAppointmentDate() {
        return appointmentDate;
    }

    public String getTitle() {
        return title;
    }

    public String getComment() {
        return comment;
    }

    public String getStatus() {
        return status;
    }

    public Client getClient() {
        return client;
    }

    public Employee getEmployee() {
        return employee;
    }

    public Service getService() {
        return service;
    }

    public void setAppointmentDate(LocalDateTime appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public void setEmployee(Employee employee) {
        this.employee = employee;
    }

    public void setService(Service service) {
        this.service = service;
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id=" + id +
                ", appointmentDate=" + appointmentDate +
                ", title='" + title + '\'' +
                ", comment='" + comment + '\'' +
                ", status='" + status + '\'' +
                ", client=" + client.getName() +
                ", employee=" + employee.getName() +
                ", service=" + service.getName() +
                '}';
    }
}
