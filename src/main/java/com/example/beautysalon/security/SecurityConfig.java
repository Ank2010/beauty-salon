package com.example.beautysalon.security;

import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.Order;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain browserSecurityFilterChain(HttpSecurity http,
            SecurityAuthenticationEntryPoint authenticationEntryPoint,
            SecurityAccessDeniedHandler accessDeniedHandler) throws Exception {
        http.securityMatcher((RequestMatcher) request -> {
                    String path = request.getServletPath();
                    return path.equals("/") || path.equals("/index.html")
                            || path.startsWith("/css/")
                            || path.startsWith("/js/")
                            || path.equals("/login")
                            || path.equals("/logout")
                            || path.startsWith("/web/")
                            || "1".equals(request.getHeader("X-Salon-Web"));
                })
                .csrf(csrf -> csrf.csrfTokenRepository(new HttpSessionCsrfTokenRepository()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .requestCache(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/", "/index.html", "/style.css", "/app.js", "/login", "/web/csrf").permitAll()
                        .requestMatchers("/web/me").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/services/**")
                        .hasAnyRole("CLIENT", "EMPLOYEE", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/clients/me")
                        .hasRole("CLIENT")

                        .requestMatchers(HttpMethod.GET, "/api/employees/me")
                        .hasRole("EMPLOYEE")

                        .requestMatchers(HttpMethod.GET, "/api/appointments/my")
                        .hasAnyRole("CLIENT", "EMPLOYEE")

                        .requestMatchers(HttpMethod.GET, "/api/schedules/my")
                        .hasRole("EMPLOYEE")

                        .requestMatchers(HttpMethod.POST, "/api/appointments")
                        .hasAnyRole("CLIENT", "ADMIN")

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/appointments/*/cancel")
                        .hasAnyRole("CLIENT", "ADMIN")

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/appointments/*/confirm")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/payments/my")
                        .hasRole("CLIENT")

                        .requestMatchers(HttpMethod.GET, "/api/availability")
                        .hasAnyRole("CLIENT", "EMPLOYEE", "ADMIN")

                        .requestMatchers("/api/**")
                        .hasRole("ADMIN")

                        .anyRequest()
                        .denyAll()


                )

                .exceptionHandling(e -> e.authenticationEntryPoint(authenticationEntryPoint).accessDeniedHandler(accessDeniedHandler))
                .formLogin(form -> form.loginPage("/").loginProcessingUrl("/login")
                        .successHandler((request, response, authentication) -> response.setStatus(204))
                        .failureHandler((request, response, exception) -> response.setStatus(401)))
                .logout(logout -> logout.logoutUrl("/logout")
                        .logoutSuccessHandler((request, response, authentication) -> response.setStatus(204)));
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityAuthenticationEntryPoint authenticationEntryPoint,
            SecurityAccessDeniedHandler accessDeniedHandler)
            throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        .requestMatchers(HttpMethod.DELETE, "/api/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/services/**")
                        .hasAnyRole("CLIENT", "EMPLOYEE", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/clients/me")
                        .hasRole("CLIENT")

                        .requestMatchers(HttpMethod.GET, "/api/employees/me")
                        .hasRole("EMPLOYEE")

                        .requestMatchers(HttpMethod.GET, "/api/appointments/my")
                        .hasAnyRole("CLIENT", "EMPLOYEE")

                        .requestMatchers(HttpMethod.GET, "/api/schedules/my")
                        .hasRole("EMPLOYEE")

                        .requestMatchers(HttpMethod.POST, "/api/appointments")
                        .hasAnyRole("CLIENT", "ADMIN")

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/appointments/*/cancel")
                        .hasAnyRole("CLIENT", "ADMIN")

                        .requestMatchers(HttpMethod.PATCH,
                                "/api/appointments/*/confirm")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/payments/my")
                        .hasRole("CLIENT")

                        .requestMatchers(HttpMethod.GET, "/api/availability")
                        .hasAnyRole("CLIENT", "EMPLOYEE", "ADMIN")

                        .requestMatchers("/api/**")
                        .hasRole("ADMIN")

                        .anyRequest()
                        .denyAll()


                )

                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                .httpBasic(basic -> basic
                        .authenticationEntryPoint(authenticationEntryPoint)
                );

        return http.build();
    }


}