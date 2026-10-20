package com.example.beautysalon.model;

import java.time.LocalDate;

public class Client extends User {

    private String email;
    private LocalDate registrationDate;

    public Client(String name, String phone,
                  String email, LocalDate registrationDate) {

        super(name, phone, UserRole.CLIENT);

        this.email = email;
        this.registrationDate = registrationDate;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getRegistrationDate() {
        return registrationDate;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setRegistrationDate(LocalDate registrationDate) {
        this.registrationDate = registrationDate;
    }

    @Override
    public String toString() {
        return super.toString() +
                ", email='" + email + '\'' +
                ", registrationDate=" + registrationDate;
    }
}
