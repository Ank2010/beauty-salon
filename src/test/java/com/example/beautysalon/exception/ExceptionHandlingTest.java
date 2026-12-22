package com.example.beautysalon.exception;

import com.example.beautysalon.model.*;
import com.example.beautysalon.repository.*;
import com.example.beautysalon.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExceptionHandlingTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 20);
    private final ApiExceptionHandler handler = new ApiExceptionHandler();


    private Client client() {
        return new Client("Анна", "Иванова", null, "+79990000001",
                "anna@example.com", LocalDate.of(2026, 1, 10));
    }

    private Schedule schedule(int start, int end) {
        Employee employee = new Employee(1, "Ольга", "Петрова", null,
                "+79990000002", "Маникюр", LocalDate.of(2025, 1, 10),
                EmployeeStatus.WORKING);
        return new Schedule(1, DATE, LocalTime.of(start, 0),
                LocalTime.of(end, 0), employee);
    }

    private Appointment appointment(int id, int hour) {
        Service procedure = new Service("Маникюр", "Ногтевой сервис", null,
                60, new BigDecimal("1500.00"));
        return new Appointment(id, DATE, LocalTime.of(hour, 0), null,
                AppointmentStatus.CONFIRMED, client(), procedure, schedule(9, 17));
    }

    // Проверяем статус и содержимое ответа обработчика.
    private void checkResponse(ResponseEntity<ErrorDto> response,
                               int status, String error, String message) {
        assertEquals(status, response.getStatusCode().value());
        ErrorDto body = response.getBody();
        assertNotNull(body);
        assertEquals(status, body.status());
        assertEquals(error, body.error());
        assertEquals(message, body.message());
        assertNotNull(body.timestamp());
        assertNotNull(body.solution());
        assertFalse(body.solution().isBlank());
    }

    @Test
    void missingClient() {
        ClientRepository repository = mock(ClientRepository.class);
        ClientService service = new ClientService(repository);
        when(repository.findById("+79990000001")).thenReturn(Optional.empty());
        var ex = assertThrows(ResourceNotFoundException.class,
                () -> service.findById("+79990000001"));
        checkResponse(handler.handleNotFound(ex), 404, "Объект не найден", ex.getMessage());
    }

    @Test
    void duplicatePhone() {
        ClientRepository repository = mock(ClientRepository.class);
        ClientService service = new ClientService(repository);
        Client item = client();
        when(repository.existsById(item.getPhone())).thenReturn(true);
        var ex = assertThrows(ResourceAlreadyExistsException.class, () -> service.create(item));
        verify(repository, never()).save(any());
        checkResponse(handler.handleAlreadyExists(ex), 409, "Объект уже существует", ex.getMessage());
    }

    @Test
    void duplicateEmail() {
        ClientRepository repository = mock(ClientRepository.class);
        ClientService service = new ClientService(repository);
        Client item = client();
        when(repository.existsByEmail(item.getEmail())).thenReturn(true);
        assertThrows(ResourceAlreadyExistsException.class, () -> service.create(item));
        verify(repository, never()).save(any());
    }

    @Test
    void invalidPhone() {
        var ex = assertThrows(InvalidDataException.class, () -> new Client(
                "Анна", "Иванова", null, "123", null, DATE));
        checkResponse(handler.handleInvalidData(ex), 400, "Некорректные данные", ex.getMessage());
    }
    @Test
    void negativeServicePrice() {
        assertThrows(InvalidDataException.class, () -> new Service(
                "Маникюр", "Ногтевой сервис", null, 60, new BigDecimal("-100")));
    }

    @Test
    void overlappingSchedules() {
        ScheduleRepository repository = mock(ScheduleRepository.class);
        ScheduleService service = new ScheduleService(repository);
        when(repository.findByKeyWorkDate(DATE)).thenReturn(List.of(schedule(9, 17)));
        var ex = assertThrows(ScheduleConflictException.class,
                () -> service.create(schedule(10, 12)));
        verify(repository, never()).save(any());
        checkResponse(handler.handleScheduleConflict(ex), 409, "Конфликт расписания", ex.getMessage());
    }

    @Test
    void appointmentOutsideShift() {
        AppointmentRepository repository = mock(AppointmentRepository.class);
        AppointmentService service = new AppointmentService(repository);
        var ex = assertThrows(AppointmentOutsideShiftException.class,
                () -> service.create(appointment(2, 23)));
        verify(repository, never()).save(any());
        checkResponse(handler.handleAppointmentOutsideShift(ex), 409,
                "Запись вне рабочей смены", ex.getMessage());
    }

    @Test
    void overlappingAppointments() {
        AppointmentRepository repository = mock(AppointmentRepository.class);
        AppointmentService service = new AppointmentService(repository);
        when(repository.findByAppointmentDate(DATE)).thenReturn(List.of(appointment(1, 10)));
        var ex = assertThrows(AppointmentConflictException.class,
                () -> service.create(appointment(2, 10)));
        verify(repository, never()).save(any());
        checkResponse(handler.handleAppointmentConflict(ex), 409, "Конфликт записей", ex.getMessage());
    }

    @Test
    void duplicatePayment() {
        PaymentRepository repository = mock(PaymentRepository.class);
        PaymentService service = new PaymentService(repository);
        Payment item = new Payment(2, new BigDecimal("1500"), null, null,
                PaymentStatus.UNPAID, appointment(1, 10));
        when(repository.existsByAppointmentId(1)).thenReturn(true);
        var ex = assertThrows(PaymentAlreadyExistsException.class, () -> service.create(item));
        verify(repository, never()).save(any());
        checkResponse(handler.handlePaymentAlreadyExists(ex), 409, "Оплата уже существует", ex.getMessage());
    }

    @Test
    void invalidPaymentDetails() {
        var ex = assertThrows(InvalidPaymentDetailsException.class,
                () -> new Payment(2, new BigDecimal("1500"), DATE, PaymentMethod.BANK_CARD,
                        PaymentStatus.UNPAID, appointment(1, 10)));
        checkResponse(handler.handleInvalidPaymentDetails(ex), 409,
                "Некорректные сведения об оплате", ex.getMessage());
    }

    @Test
    void invalidDatabaseValue() {
        var ex = assertThrows(DataConversionException.class,
                () -> new PaymentStatusConverter().convertToEntityAttribute("unknown"));
        checkResponse(handler.handleDataConversion(ex), 500, "Ошибка преобразования данных",
                "Не удалось преобразовать значение из базы данных");
    }

    @Test
    void unreadableJsonHandler() {
        var ex = mock(HttpMessageNotReadableException.class);
        checkResponse(handler.handleUnreadableMessage(ex), 400, "Ошибка чтения запроса",
                "Тело запроса отсутствует или содержит некорректные данные");
    }

    @Test
    void databaseIntegrityHandler() {
        var ex = new DataIntegrityViolationException("test");
        checkResponse(handler.handleDataIntegrity(ex), 409, "Нарушение целостности данных",
                "Операция нарушает ограничения базы данных");
    }

    @Test
    void businessLogicHandler() {
        var ex = new BusinessLogicException("Тестовое нарушение");
        checkResponse(handler.handleBusinessLogic(ex), 409, "Нарушение бизнес-логики", ex.getMessage());
    }
}