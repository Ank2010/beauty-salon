package com.example.beautysalon.security;

import lombok.extern.slf4j.Slf4j;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
@Slf4j
public class SecurityAuthenticationEntryPoint
        implements AuthenticationEntryPoint {

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {

        log.warn("Ошибка аутентификации: метод={}", request.getMethod());

        response.setStatus(401);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("WWW-Authenticate",
                "Basic realm=\"Beauty Salon\"");

        response.getWriter().write("""
                {
                    "timestamp": "%s",
                    "status": 401,
                    "error": "Ошибка аутентификации",
                    "message": "Не указан или неверен логин или пароль",
                    "solution": "Проверьте данные для входа"
                }
                """.formatted(LocalDateTime.now()));
    }
}