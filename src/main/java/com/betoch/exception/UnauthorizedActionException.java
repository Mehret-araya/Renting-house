package com.betoch.exception;

/** Thrown when a user tries something their role does not allow. */
public class UnauthorizedActionException extends RuntimeException {
    public UnauthorizedActionException(String message) {
        super(message);
    }
}