package com.example.beautysalon.repository;

import com.example.beautysalon.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserAccountRepository
        extends JpaRepository<UserAccount, Integer> {

    Optional<UserAccount> findByUsername(String username);
}
