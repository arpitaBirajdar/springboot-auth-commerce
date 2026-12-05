package org.techpulse.regloginesldemo.exception;

public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException() {
        super("An account with this email already exists.");
    }

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
