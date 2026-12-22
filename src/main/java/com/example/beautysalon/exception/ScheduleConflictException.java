package com.example.beautysalon.exception;

public class ScheduleConflictException
        extends BusinessLogicException {

    public ScheduleConflictException(String message) {
        super(message);
    }
}
