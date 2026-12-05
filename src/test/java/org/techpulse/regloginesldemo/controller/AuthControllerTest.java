package org.techpulse.regloginesldemo.controller;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.techpulse.regloginesldemo.client.Auth0LoginClient;
import org.techpulse.regloginesldemo.client.Auth0ManagementClient;
import org.techpulse.regloginesldemo.dto.LoginRequest;
import org.techpulse.regloginesldemo.dto.LoginResponse;
import org.techpulse.regloginesldemo.dto.RegisterRequest;
import org.techpulse.regloginesldemo.dto.RegisterResponse;
import org.techpulse.regloginesldemo.exception.Auth0ServiceException;
import org.techpulse.regloginesldemo.exception.EmailAlreadyExistsException;
import org.techpulse.regloginesldemo.exception.InvalidCredentialsException;
import org.techpulse.regloginesldemo.services.AuthService;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    @Mock
    Auth0ManagementClient auth0ManagementClient;
    @Mock
    Auth0LoginClient auth0LoginClient;
    @InjectMocks
    AuthService authService;


  public static RegisterResponse registerResponse = new RegisterResponse();
    @BeforeAll
    static void setUp(){


        registerResponse.setEmail("test@gmail.com");
        registerResponse.setMessage("Customer registered successfully");
        registerResponse.setAuth0UserId("221");
    }

    @Test
    void registerTest() {

        //arrange
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setEmail("test@gmail.com");
        registerRequest.setFirstName("test");
        registerRequest.setLastName("test");
        registerRequest.setPassword("test123");




       when(auth0ManagementClient.createUser(
                registerRequest.getFirstName(),
                registerRequest.getLastName(),
                registerRequest.getEmail(),
                registerRequest.getPassword()
        )).thenReturn("auth0|123456");



        //act
        RegisterResponse result = authService.register(registerRequest);
        //assert
        assertNotNull(result);
        assertEquals(registerResponse.getEmail(), result.getEmail());
        assertEquals("Customer registered successfully", result.getMessage());


       verify(auth0ManagementClient, times(1)).createUser(
                registerRequest.getFirstName(),
                registerRequest.getLastName(),
                registerRequest.getEmail(),
                registerRequest.getPassword()
       );
    }



    //Log in test cases
    @Test
    void loginTest() {

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setEmail("test@gmail.com");
        loginRequest.setPassword("test123");

Map<String , Object> tokens= new HashMap<>();
        tokens.put("access_token", "access-token-123");
        tokens.put("refresh_token", "refresh-token-123");
        tokens.put("token_type", "Bearer");
        tokens.put("expires_in", 86400);

        Map<String,Object> userInfo = new HashMap<>();
        userInfo.put("userIdAuth0", "auth0|123456");

        when(auth0LoginClient.login(loginRequest.getEmail(), loginRequest.getPassword()))
                .thenReturn(tokens);
        when(auth0LoginClient.getUserInfo(anyString())).thenReturn(userInfo);


        //act
        LoginResponse result = authService.login(loginRequest);
        //assert
        assertNotNull(result);
    }

    // 2. Email already exists (HTTP 409)
    @Test
    void shouldThrowEmailAlreadyExistsException() {

        // Arrange
        RegisterRequest request = createRequest();

        RestClientResponseException exception =
                createHttpException(HttpStatus.CONFLICT);

        when(auth0ManagementClient.createUser(
                anyString(), anyString(), anyString(), anyString()
        )).thenThrow(exception);

        // Act & Assert
        assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(request)
        );

        verify(auth0ManagementClient).createUser(
                anyString(), anyString(), anyString(), anyString()
        );
    }


    // 3. Bad request (HTTP 400)
    @Test
    void shouldRethrowExceptionWhenAuth0ReturnsBadRequest() {

        // Arrange
        RegisterRequest request = createRequest();

        RestClientResponseException exception =
                createHttpException(HttpStatus.BAD_REQUEST);

        when(auth0ManagementClient.createUser(
                anyString(), anyString(), anyString(), anyString()
        )).thenThrow(exception);

        // Act & Assert
        RestClientResponseException actualException =
                assertThrows(
                        RestClientResponseException.class,
                        () -> authService.register(request)
                );

        assertSame(exception, actualException);
    }


    // 4. Other HTTP errors (e.g. HTTP 500)
    @Test
    void shouldThrowAuth0ServiceExceptionForOtherHttpErrors() {

        // Arrange
        RegisterRequest request = createRequest();

        RestClientResponseException exception =
                createHttpException(HttpStatus.INTERNAL_SERVER_ERROR);

        when(auth0ManagementClient.createUser(
                anyString(), anyString(), anyString(), anyString()
        )).thenThrow(exception);

        // Act & Assert
        Auth0ServiceException actualException =
                assertThrows(
                        Auth0ServiceException.class,
                        () -> authService.register(request)
                );

        assertEquals(
                "Auth0 registration request failed.",
                actualException.getMessage()
        );

        assertSame(exception, actualException.getCause());
    }


    // 5. Auth0 connection failure
    @Test
    void shouldThrowAuth0ServiceExceptionWhenConnectionFails() {

        // Arrange
        RegisterRequest request = createRequest();

        RestClientException exception =
                new RestClientException("Connection timeout");

        when(auth0ManagementClient.createUser(
                anyString(), anyString(), anyString(), anyString()
        )).thenThrow(exception);

        // Act & Assert
        Auth0ServiceException actualException =
                assertThrows(
                        Auth0ServiceException.class,
                        () -> authService.register(request)
                );

        assertEquals(
                "Could not connect to Auth0 during registration.",
                actualException.getMessage()
        );

        assertSame(exception, actualException.getCause());
    }


    // Common request object
    private RegisterRequest createRequest() {

        RegisterRequest request = new RegisterRequest();

        request.setFirstName("Rohit");
        request.setLastName("Birajdar");
        request.setEmail("rohit@gmail.com");
        request.setPassword("Password@123");

        return request;
    }


    // Common HTTP exception
    private RestClientResponseException createHttpException(
            HttpStatus status) {

        return new RestClientResponseException(
                "Auth0 error",
                status,
                status.getReasonPhrase(),
                HttpHeaders.EMPTY,
                new byte[0],
                null
        );
    }

}
