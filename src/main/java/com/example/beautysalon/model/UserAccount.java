package com.example.beautysalon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "user_accounts")
@Getter
@Setter
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Column(name = "client_phone", unique = true, length = 12)
    private String clientPhone;

    @Column(name = "employee_id", unique = true)
    private Integer employeeId;

    protected UserAccount() {
    }

    public UserAccount(String username, String password,
                       UserRole role, String clientPhone,
                       Integer employeeId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.clientPhone = clientPhone;
        this.employeeId = employeeId;
    }
}