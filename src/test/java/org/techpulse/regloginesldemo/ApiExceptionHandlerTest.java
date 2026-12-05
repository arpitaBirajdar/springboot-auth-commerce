package org.techpulse.regloginesldemo;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.techpulse.regloginesldemo.exception.GlobalExceptionHandler;
import org.techpulse.regloginesldemo.exception.EmailAlreadyExistsException;
import org.techpulse.regloginesldemo.exception.InvalidCredentialsException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiExceptionHandlerTest {

    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();

    @Test
    void invalidCredentialsReturnUnauthorized() {
        var response = exceptionHandler.handleInvalidCredentials(
                new InvalidCredentialsException());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid email or password.", response.getBody().message());
    }

    @Test
    void existingEmailReturnsConflict() {
        var response = exceptionHandler.handleEmailAlreadyExists(
                new EmailAlreadyExistsException());

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(
                "An account with this email already exists.",
                response.getBody().message());
    }

    @Test
    void passwordPolicyErrorReturnsSafeMessage() {
        var exception = badRequest(
                """
                {"name":"PasswordStrengthError","description":"Password does not meet policy"}
                """);

        var response = exceptionHandler.handleAuth0ResponseException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Password does not meet the required security policy.",
                response.getBody().message());
    }

    @Test
    void otherAuth0BadRequestDoesNotExposeUpstreamDetails() {
        var exception = badRequest(
                """
                {"message":"Sensitive upstream detail"}
                """);

        var response = exceptionHandler.handleAuth0ResponseException(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Registration request could not be processed.",
                response.getBody().message());
    }

    private HttpClientErrorException badRequest(String body) {
        return HttpClientErrorException.create(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                HttpHeaders.EMPTY,
                body.getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8);
    }
}
