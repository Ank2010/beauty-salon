package com.example.beautysalon.model;

import com.example.beautysalon.exception.DataConversionException;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AppointmentStatusConverter
        implements AttributeConverter<AppointmentStatus, String> {

    @Override
    public String convertToDatabaseColumn(AppointmentStatus status) {
        return status == null ? null : status.getDatabaseValue();
    }

    @Override
    public AppointmentStatus convertToEntityAttribute(String value) {

        if (value == null) {
            return null;
        }

        for (AppointmentStatus status : AppointmentStatus.values()) {
            if (status.getDatabaseValue().equals(value)) {
                return status;
            }
        }

        throw new DataConversionException(
                "Неизвестный статус записи: " + value
        );
    }
}