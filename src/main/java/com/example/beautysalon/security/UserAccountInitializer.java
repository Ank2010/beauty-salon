package com.example.beautysalon.security;

import lombok.extern.slf4j.Slf4j;
import com.example.beautysalon.model.UserAccount;
import com.example.beautysalon.model.UserRole;
import com.example.beautysalon.repository.UserAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "app.seed-users",
        havingValue = "true"
)
@Slf4j
public class UserAccountInitializer implements CommandLineRunner {

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        createAccount(
                "admin", "admin123",
                UserRole.ADMIN, null, null
        );

        createAccount(
                "client", "client123",
                UserRole.CLIENT, "+79990000001", null
        );

        createAccount(
                "employee", "employee123",
                UserRole.EMPLOYEE, null, 9001
        );
    }

    private void createAccount(
            String username,
            String password,
            UserRole role,
            String clientPhone,
            Integer employeeId) {

        if (repository.findByUsername(username).isEmpty()) {

            UserAccount account = new UserAccount(
                    username,
                    passwordEncoder.encode(password),
                    role,
                    clientPhone,
                    employeeId
            );

            repository.save(account);
            log.info("Создана тестовая учетная запись: роль={}", role);
        }
    }
}