
package com.example.beautysalon.model;

import com.example.beautysalon.exception.DataConversionException;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class EmployeeStatusConverter
        implements AttributeConverter<EmployeeStatus, String> {

    @Override
    public String convertToDatabaseColumn(EmployeeStatus status) {
        return status == null ? null : status.getDatabaseValue();
    }

    @Override
    public EmployeeStatus convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }

        for (EmployeeStatus status : EmployeeStatus.values()) {
            if (status.getDatabaseValue().equals(value)) {
                return status;
            }
        }

        throw new DataConversionException(
                "Неизвестный статус сотрудника: " + value
        );
    }
}

