
package com.example.beautysalon.model;

import com.example.beautysalon.exception.DataConversionException;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class PaymentMethodConverter
        implements AttributeConverter<PaymentMethod, String> {

    @Override
    public String convertToDatabaseColumn(PaymentMethod method) {
        return method == null ? null : method.getDatabaseValue();
    }

    @Override
    public PaymentMethod convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }

        for (PaymentMethod method : PaymentMethod.values()) {
            if (method.getDatabaseValue().equals(value)) {
                return method;
            }
        }

        throw new DataConversionException(
                "Неизвестный способ оплаты: " + value
        );
    }
}
