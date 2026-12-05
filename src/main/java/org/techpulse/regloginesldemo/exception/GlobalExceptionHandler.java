package org.techpulse.regloginesldemo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.techpulse.regloginesldemo.dto.ApiErrorResponse;

import java.util.Locale;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String PASSWORD_POLICY_MESSAGE =
            "Password does not meet the required security policy.";
    private static final String INVALID_REQUEST_MESSAGE =
            "Registration request could not be processed.";
    private static final String SERVICE_UNAVAILABLE_MESSAGE =
            "Registration service is temporarily unavailable.";

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalidCredentials(
            InvalidCredentialsException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ApiErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiErrorResponse> handleEmailAlreadyExists(
            EmailAlreadyExistsException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(Auth0ServiceException.class)
    public ResponseEntity<ApiErrorResponse> handleAuth0ServiceException(
            Auth0ServiceException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(new ApiErrorResponse(SERVICE_UNAVAILABLE_MESSAGE));
    }

    @ExceptionHandler(RestClientResponseException.class)
    public ResponseEntity<ApiErrorResponse> handleAuth0ResponseException(
            RestClientResponseException exception) {
        if (exception.getStatusCode().value() == HttpStatus.BAD_REQUEST.value()) {
            String message = isPasswordPolicyError(exception)
                    ? PASSWORD_POLICY_MESSAGE
                    : INVALID_REQUEST_MESSAGE;

            return ResponseEntity.badRequest()
                    .body(new ApiErrorResponse(message));
        }

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(new ApiErrorResponse(SERVICE_UNAVAILABLE_MESSAGE));
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ApiErrorResponse> handleAuth0ConnectionException(
            RestClientException exception) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(new ApiErrorResponse(SERVICE_UNAVAILABLE_MESSAGE));
    }

    private boolean isPasswordPolicyError(RestClientResponseException exception) {
        String details = exception.getResponseBodyAsString().toLowerCase(Locale.ROOT);
        return details.contains("password")
                && (details.contains("policy")
                || details.contains("strength")
                || details.contains("weak")
                || details.contains("complexity")
                || details.contains("minimum")
                || details.contains("must contain"));
    }
}
