package com.betoch.exception;

public final class FirstAdminAlreadyExistsException extends RuntimeException {
    public FirstAdminAlreadyExistsException() { super("Initial administrator setup has already been completed."); }
}
