package org.techpulse.regloginesldemo.controller;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.techpulse.regloginesldemo.dto.LoginRequest;
import org.techpulse.regloginesldemo.dto.LoginResponse;
import org.techpulse.regloginesldemo.dto.RegisterRequest;
import org.techpulse.regloginesldemo.dto.RegisterResponse;
import org.techpulse.regloginesldemo.services.AuthService;



@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {

        System.out.println("Register controller reachd: ");
    RegisterResponse response = authService.register(registerRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> getCurrentCustomer(@Valid @RequestBody LoginRequest loginRequest) {

        LoginResponse response = authService.login(loginRequest);
        
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/private")
    public String getPrivateApiResponse(){
        return "Private api acceessed";
    }
}
