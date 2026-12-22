package com.example.beautysalon.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;

@RestControllerAdvice
@Slf4j
public class ApiExceptionHandler {

    private ResponseEntity<ErrorDto> buildResponse(
            HttpStatus status,
            String error,
            String message,
            String solution) {

        if (status.is5xxServerError()) {
            log.error("Ошибка API: статус={}, тип={}", status.value(), error);
        } else {
            log.warn("Ошибка API: статус={}, тип={}", status.value(), error);
        }

        ErrorDto dto = new ErrorDto(
                LocalDateTime.now(),
                status.value(),
                error,
                message,
                solution
        );

        return ResponseEntity.status(status).body(dto);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorDto> handleNotFound(
            ResourceNotFoundException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Объект не найден",
                ex.getMessage(),
                "Проверьте идентификатор объекта"
        );
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorDto> handleAlreadyExists(
            ResourceAlreadyExistsException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Объект уже существует",
                ex.getMessage(),
                "Используйте уникальные данные"
        );
    }

    @ExceptionHandler(InvalidDataException.class)
    public ResponseEntity<ErrorDto> handleInvalidData(
            InvalidDataException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Некорректные данные",
                ex.getMessage(),
                "Проверьте введенные данные"
        );
    }

    @ExceptionHandler(BusinessLogicException.class)
    public ResponseEntity<ErrorDto> handleBusinessLogic(
            BusinessLogicException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Нарушение бизнес-логики",
                ex.getMessage(),
                "Проверьте условия выполнения операции"
        );
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<ErrorDto> handleNoSuchElement(
            NoSuchElementException ex) {

        return buildResponse(
                HttpStatus.NOT_FOUND,
                "Объект не найден",
                ex.getMessage(),
                "Проверьте идентификатор объекта"
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorDto> handleIllegalArgument(
            IllegalArgumentException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Недопустимый аргумент",
                ex.getMessage(),
                "Проверьте значения параметров"
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDto> handleUnreadableMessage(
            HttpMessageNotReadableException ex) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Ошибка чтения запроса",
                "Тело запроса отсутствует или содержит некорректные данные",
                "Проверьте формат JSON и типы полей"
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorDto> handleDataIntegrity(
            DataIntegrityViolationException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Нарушение целостности данных",
                "Операция нарушает ограничения базы данных",
                "Проверьте уникальность данных, связи и ограничения полей"
        );
    }

    @ExceptionHandler(ScheduleConflictException.class)
    public ResponseEntity<ErrorDto> handleScheduleConflict(
            ScheduleConflictException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Конфликт расписания",
                ex.getMessage(),
                "Выберите другое время смены, рабочее место или сотрудника"
        );
    }

    @ExceptionHandler(AppointmentConflictException.class)
    public ResponseEntity<ErrorDto> handleAppointmentConflict(
            AppointmentConflictException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Конфликт записей",
                ex.getMessage(),
                "Выберите другое время записи или другого сотрудника"
        );
    }

    @ExceptionHandler(AppointmentOutsideShiftException.class)
    public ResponseEntity<ErrorDto> handleAppointmentOutsideShift(
            AppointmentOutsideShiftException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Запись вне рабочей смены",
                ex.getMessage(),
                "Выберите подходящую смену с учетом длительности услуги"
        );
    }

    @ExceptionHandler(DataConversionException.class)
    public ResponseEntity<ErrorDto> handleDataConversion(
            DataConversionException ex) {

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ошибка преобразования данных",
                "Не удалось преобразовать значение из базы данных",
                "Обратитесь к администратору системы"
        );
    }

    @ExceptionHandler(PaymentAlreadyExistsException.class)
    public ResponseEntity<ErrorDto> handlePaymentAlreadyExists(
            PaymentAlreadyExistsException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Оплата уже существует",
                ex.getMessage(),
                "Измените существующую оплату вместо создания новой"
        );
    }

    @ExceptionHandler(InvalidPaymentDetailsException.class)
    public ResponseEntity<ErrorDto> handleInvalidPaymentDetails(
            InvalidPaymentDetailsException ex) {

        return buildResponse(
                HttpStatus.CONFLICT,
                "Некорректные сведения об оплате",
                ex.getMessage(),
                "Укажите дату и способ оплаты в соответствии со статусом"
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDto> handleAccessDenied(
            AccessDeniedException ex) {

        return buildResponse(
                HttpStatus.FORBIDDEN,
                "Доступ запрещен",
                ex.getMessage(),
                "Выполняйте операции только со своими данными"
        );
    }
}
