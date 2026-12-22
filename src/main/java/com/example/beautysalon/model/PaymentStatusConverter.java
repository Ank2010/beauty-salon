
package com.example.beautysalon.model;

import com.example.beautysalon.exception.DataConversionException;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PaymentStatusConverter
        implements AttributeConverter<PaymentStatus, String> {

    @Override
    public String convertToDatabaseColumn(PaymentStatus status) {
        return status == null ? null : status.getDatabaseValue();
    }

    @Override
    public PaymentStatus convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }

        for (PaymentStatus status : PaymentStatus.values()) {
            if (status.getDatabaseValue().equals(value)) {
                return status;
            }
        }

        throw new DataConversionException(
                "Неизвестный статус оплаты: " + value
        );
    }
}

