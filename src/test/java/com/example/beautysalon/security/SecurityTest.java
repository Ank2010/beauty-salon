package com.example.beautysalon.security;

import com.example.beautysalon.controller.*;
import com.example.beautysalon.exception.ApiExceptionHandler;
import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.*;
import com.example.beautysalon.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {ClientController.class, AppointmentController.class,
        ScheduleController.class, PaymentController.class, AvailabilityController.class})
@Import({SecurityConfig.class, CustomUserDetailsService.class,
        SecurityAuthenticationEntryPoint.class, SecurityAccessDeniedHandler.class,
        ApiExceptionHandler.class, AppointmentService.class})
class SecurityTest {
    private static final String PHONE = "+79990000001";
    private static final String OTHER = "+79990000003";
    private static final String PASSWORD = "test123";
    private static final LocalDate DATE = LocalDate.of(2030, 1, 10);

    @Autowired MockMvc mvc;
    @Autowired PasswordEncoder encoder;
    @MockitoBean UserAccountRepository accounts;
    @MockitoBean ClientService clientService;
    @MockitoBean ScheduleService scheduleService;
    @MockitoBean PaymentService paymentService;
    @MockitoBean AvailabilityService availabilityService;
    @MockitoBean AppointmentRepository appointments;
    @MockitoBean ClientRepository clients;
    @MockitoBean ServiceRepository services;
    @MockitoBean ScheduleRepository schedules;
    @MockitoBean EmployeeRepository employees;
    @MockitoBean PaymentRepository payments;

    private Client client(String phone) {
        return new Client("Анна", "Иванова", null, phone, null, LocalDate.of(2026, 1, 10));
    }

    private com.example.beautysalon.model.Service salonService() {
        return new com.example.beautysalon.model.Service("Маникюр", "Ногтевой сервис", null, 60, new BigDecimal("1500.00"));
    }

    private Schedule shift() {
        return new Schedule(1, DATE, LocalTime.of(9, 0), LocalTime.of(17, 0),
                new Employee(101, "Ольга", "Петрова", null, "+79990000002",
                        "Ногтевой сервис", LocalDate.of(2025, 1, 10), EmployeeStatus.WORKING));
    }

    @BeforeEach
    void setup() {
        String hash = encoder.encode(PASSWORD);
        when(accounts.findByUsername("client")).thenReturn(Optional.of(new UserAccount("client", hash, UserRole.CLIENT, PHONE, null)));
        when(accounts.findByUsername("admin")).thenReturn(Optional.of(new UserAccount("admin", hash, UserRole.ADMIN, null, null)));
        when(accounts.findByUsername("employee")).thenReturn(Optional.of(new UserAccount("employee", hash, UserRole.EMPLOYEE, null, 101)));
    }

    @Test void anonymousIsUnauthorized() throws Exception {
        mvc.perform(get("/api/clients")).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401));
    }
    @Test void wrongPasswordIsUnauthorized() throws Exception {
        mvc.perform(get("/api/clients").with(httpBasic("admin", "wrong"))).andExpect(status().isUnauthorized());
    }
    @Test void adminCanListClients() throws Exception {
        when(clientService.findAll()).thenReturn(List.of());
        mvc.perform(get("/api/clients").with(httpBasic("admin", PASSWORD))).andExpect(status().isOk());
    }
    @Test void clientCannotListClients() throws Exception {
        mvc.perform(get("/api/clients").with(httpBasic("client", PASSWORD))).andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        verifyNoInteractions(clientService);
    }
    @Test void clientCanReadOwnProfile() throws Exception {
        when(clientService.findById(PHONE)).thenReturn(client(PHONE));
        mvc.perform(get("/api/clients/me").with(httpBasic("client", PASSWORD))).andExpect(status().isOk()).andExpect(jsonPath("$.phone").value(PHONE));
        verify(clientService).findById(PHONE);
    }
    @Test void employeeCanReadOwnSchedule() throws Exception {
        when(scheduleService.findByEmployee(101)).thenReturn(List.of());
        mvc.perform(get("/api/schedules/my").with(httpBasic("employee", PASSWORD))).andExpect(status().isOk());
        verify(scheduleService).findByEmployee(101);
    }
    @Test void clientCanReadOwnPayments() throws Exception {
        when(paymentService.findByClient(PHONE)).thenReturn(List.of());
        mvc.perform(get("/api/payments/my").with(httpBasic("client", PASSWORD))).andExpect(status().isOk());
        verify(paymentService).findByClient(PHONE);
    }
    @Test void clientCannotDelete() throws Exception {
        mvc.perform(delete("/api/appointments/1").with(httpBasic("client", PASSWORD))).andExpect(status().isForbidden());
        verifyNoInteractions(appointments);
    }
    @Test void clientCannotConfirm() throws Exception {
        mvc.perform(patch("/api/appointments/1/confirm").with(httpBasic("client", PASSWORD))).andExpect(status().isForbidden());
        verifyNoInteractions(appointments);
    }
    @Test void clientCannotCancelOtherAppointment() throws Exception {
        Appointment other = new Appointment(1, DATE, LocalTime.of(10, 0), null, AppointmentStatus.CONFIRMED, client(OTHER), salonService(), shift());
        when(appointments.findById(1)).thenReturn(Optional.of(other));
        mvc.perform(patch("/api/appointments/1/cancel").with(httpBasic("client", PASSWORD))).andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403));
        verify(appointments, never()).save(any());
    }
    private void prepareCreation() {
        when(clients.findById(PHONE)).thenReturn(Optional.of(client(PHONE)));
        when(services.findById("Маникюр")).thenReturn(Optional.of(salonService()));
        when(schedules.findById(any(ScheduleKey.class))).thenReturn(Optional.of(shift()));
        when(appointments.findByAppointmentDate(DATE)).thenReturn(List.of());
        when(appointments.save(any(Appointment.class))).thenAnswer(i -> i.getArgument(0));
    }
    private org.springframework.test.web.servlet.ResultActions createAsClient() throws Exception {
        prepareCreation();
        return mvc.perform(post("/api/appointments").with(httpBasic("client", PASSWORD))
                .contentType("application/json").content("""
                {"id":1,"appointmentDate":"2030-01-10","appointmentTime":"10:00:00",
                "status":"CONFIRMED","clientPhone":"+79990000003","serviceName":"Маникюр",
                "workplaceId":1,"shiftStartTime":"09:00:00"}
                """)).andExpect(status().isCreated());
    }
    @Test void clientCannotChooseOtherPhone() throws Exception {
        createAsClient().andExpect(jsonPath("$.clientPhone").value(PHONE));
        verify(clients, never()).findById(OTHER);
    }
    @Test void clientCannotCreateConfirmedAppointment() throws Exception {
        createAsClient().andExpect(jsonPath("$.status").value("UNCONFIRMED"));
        verify(appointments).save(argThat(a -> a.getStatus() == AppointmentStatus.UNCONFIRMED));
    }
    @Test void clientCanReadAvailability() throws Exception {
        when(availabilityService.findAvailable("Маникюр", DATE, PHONE)).thenReturn(List.of());
        mvc.perform(get("/api/availability").param("serviceName", "Маникюр").param("date", DATE.toString()).with(httpBasic("client", PASSWORD))).andExpect(status().isOk());
        verify(availabilityService).findAvailable("Маникюр", DATE, PHONE);
    }
}
