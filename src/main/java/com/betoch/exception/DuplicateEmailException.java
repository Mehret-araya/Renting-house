package com.betoch.exception;

public final class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) { super("An account already exists for " + email + "."); }
}
