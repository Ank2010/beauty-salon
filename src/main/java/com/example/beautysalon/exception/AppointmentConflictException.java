package com.example.beautysalon.exception;

public class AppointmentConflictException
        extends BusinessLogicException {

    public AppointmentConflictException(String message) {
        super(message);
    }
}
