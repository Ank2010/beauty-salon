package com.example.beautysalon.model;

public class Admin extends User {

    public Admin(String name, String phone) {
        super(name, phone, UserRole.ADMIN);
    }
}
