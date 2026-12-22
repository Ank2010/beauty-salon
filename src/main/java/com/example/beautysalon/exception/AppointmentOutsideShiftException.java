package com.example.beautysalon.exception;

public class AppointmentOutsideShiftException
        extends BusinessLogicException {

    public AppointmentOutsideShiftException(String message) {
        super(message);
    }
}