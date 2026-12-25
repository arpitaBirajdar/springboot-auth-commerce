package org.techpulse.regloginesldemo.services;


import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.techpulse.regloginesldemo.client.Auth0LoginClient;
import org.techpulse.regloginesldemo.client.Auth0ManagementClient;
import org.techpulse.regloginesldemo.dto.LoginRequest;
import org.techpulse.regloginesldemo.dto.LoginResponse;
import org.techpulse.regloginesldemo.dto.RegisterRequest;
import org.techpulse.regloginesldemo.dto.RegisterResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.techpulse.regloginesldemo.exception.Auth0ServiceException;
import org.techpulse.regloginesldemo.exception.EmailAlreadyExistsException;
import org.techpulse.regloginesldemo.exception.InvalidCredentialsException;

import java.util.Map;

@Service
public class AuthService {

    private final Auth0ManagementClient auth0ManagementClient;
    private final Auth0LoginClient auth0LoginClient;

    private final CommercetoolsCustomerService customerService;

    public AuthService(Auth0ManagementClient auth0ManagementClient, Auth0LoginClient auth0LoginClient, CommercetoolsCustomerService customerService) {
        this.auth0ManagementClient = auth0ManagementClient;
        this.auth0LoginClient = auth0LoginClient;
        this.customerService = customerService;
    }

    public ResponseEntity<ApiSuccessResponse> register(RegisterRequest request) {
        try {
            String userId = auth0ManagementClient.createUser(
                    request.getFirstName(),
                    request.getLastName(),
                    request.getEmail(),
                    request.getPassword()
            );
            RegisterResponse customerCommercetools = customerService.createCustomerProfile(userId, request);
            
            RegisterResponse registerResponse = new RegisterResponse(
                    "Customer registered successfully",
                    request.getEmail(),
                    userId
            );
            return registerResponse;

        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == HttpStatus.CONFLICT.value()) {
                throw new EmailAlreadyExistsException();
            }
            if (exception.getStatusCode().value() == HttpStatus.BAD_REQUEST.value()) {
                throw exception;
            }
            throw new Auth0ServiceException(
                    "Auth0 registration request failed.", exception);
        } catch (RestClientException exception) {
            throw new Auth0ServiceException(
                    "Could not connect to Auth0 during registration.", exception);
        }
    }

    public LoginResponse login(LoginRequest request) {
        try {
            Map<String, Object> tokens = auth0LoginClient.login(
                    request.getEmail(),
                    request.getPassword()
            );

            String accessToken = (String) tokens.get("access_token");


            Map<String, Object> userInfo = auth0LoginClient.getUserInfo(accessToken);

            LoginResponse loginResult = new LoginResponse(
                    (String) userInfo.get("sub"),
                    accessToken,
                    (String) tokens.get("refresh_token"),
                    (String) tokens.get("token_type"),
                    ((Number) tokens.get("expires_in")).longValue()
            );
            return loginResult;
        } catch (RestClientResponseException exception) {
            int status = exception.getStatusCode().value();
            String details = exception.getResponseBodyAsString()
                    .toLowerCase(java.util.Locale.ROOT);
            if (status == HttpStatus.UNAUTHORIZED.value()
                    || status == HttpStatus.FORBIDDEN.value()
                    || (status == HttpStatus.BAD_REQUEST.value()
                    && (details.contains("invalid_grant")
                    || details.contains("invalid credentials")))) {
                throw new InvalidCredentialsException();
            }
            throw new Auth0ServiceException("Auth0 login request failed.", exception);
        } catch (RestClientException exception) {
            throw new Auth0ServiceException(
                    "Could not connect to Auth0 during login.", exception);
        }
    }
}