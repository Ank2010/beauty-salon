package com.example.beautysalon.exception;

public class InvalidPaymentDetailsException
        extends BusinessLogicException {

    public InvalidPaymentDetailsException(String message) {
        super(message);
    }
}