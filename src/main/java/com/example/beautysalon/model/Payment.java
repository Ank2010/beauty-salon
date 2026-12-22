
package com.example.beautysalon.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.ColumnTransformer;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @Column(name = "payment_id")
    private Integer id;

    @Column(name = "amount", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Convert(converter = PaymentMethodConverter.class)
    @Column(name = "payment_method",
            columnDefinition = "payment_method")
    @ColumnTransformer(write = "?::payment_method")
    private PaymentMethod paymentMethod;

    @Convert(converter = PaymentStatusConverter.class)
    @Column(name = "payment_status", nullable = false,
            columnDefinition = "payment_status")
    @ColumnTransformer(write = "?::payment_status")
    private PaymentStatus paymentStatus;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id",
            nullable = false, unique = true)
    private Appointment appointment;

    protected Payment() {
        // Конструктор для JPA
    }

    public Payment(Integer id, BigDecimal amount,
                   LocalDate paymentDate,
                   PaymentMethod paymentMethod,
                   PaymentStatus paymentStatus,
                   Appointment appointment) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "ID оплаты обязателен"
            );
        }

        this.id = id;
        setAmount(amount);
        setAppointment(appointment);
        updatePaymentDetails(
                paymentDate, paymentMethod, paymentStatus
        );
    }

    public Integer getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public Appointment getAppointment() {
        return appointment;
    }

    public void setAmount(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException(
                    "Сумма не может быть отрицательной"
            );
        }
        this.amount = amount;
    }

    public void setAppointment(Appointment appointment) {
        if (appointment == null) {
            throw new IllegalArgumentException(
                    "Запись обязательна"
            );
        }
        this.appointment = appointment;
    }

    public void updatePaymentDetails(
            LocalDate date,
            PaymentMethod method,
            PaymentStatus status) {

        if (status == null) {
            throw new IllegalArgumentException(
                    "Статус оплаты обязателен"
            );
        }

        if (status == PaymentStatus.UNPAID) {
            if (date != null || method != null) {
                throw new IllegalArgumentException(
                        "Для неоплаченной записи дата и способ должны быть пустыми"
                );
            }
        } else if (date == null || method == null) {
            throw new IllegalArgumentException(
                    "Для оплаты или возврата нужны дата и способ"
            );
        }

        this.paymentDate = date;
        this.paymentMethod = method;
        this.paymentStatus = status;
    }
}
