package com.javapplication.Java.exception;

/** Thrown when a domain or business rule is violated. */
public class BusinessRuleException extends RuntimeException {
    public BusinessRuleException(String message) {
        super(message);
    }
}
