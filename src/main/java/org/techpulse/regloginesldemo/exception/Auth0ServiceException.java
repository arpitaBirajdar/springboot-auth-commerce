package org.techpulse.regloginesldemo.exception;

public class Auth0ServiceException extends RuntimeException {

    public Auth0ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
