package com.example.beautysalon.security;

import lombok.extern.slf4j.Slf4j;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@Slf4j
public class SecurityAccessDeniedHandler
        implements AccessDeniedHandler {

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception)
            throws IOException {

        log.warn("Отказано в доступе: метод={}", request.getMethod());

        response.setStatus(403);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write("""
                {
                    "timestamp": "%s",
                    "status": 403,
                    "error": "Доступ запрещен",
                    "message": "Недостаточно прав для выполнения операции",
                    "solution": "Обратитесь к администратору"
                }
                """.formatted(LocalDateTime.now()));
    }
}