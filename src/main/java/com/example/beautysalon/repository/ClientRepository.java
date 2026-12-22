package com.example.beautysalon.repository;

import com.example.beautysalon.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository
        extends JpaRepository<Client, String> {

    boolean existsByEmail(String email);

    boolean existsByEmailAndPhoneNot(String email, String phone);
}
