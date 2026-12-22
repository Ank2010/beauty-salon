package com.example.beautysalon.exception;

public class PaymentAlreadyExistsException
        extends ResourceAlreadyExistsException {

    public PaymentAlreadyExistsException(String message) {
        super(message);
    }
}