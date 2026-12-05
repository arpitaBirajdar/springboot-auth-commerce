package org.techpulse.regloginesldemo.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {

    // Public API
    @GetMapping("/public/health")
    public Map<String, String> health() {

        return Map.of(
                "status", "UP",
                "message", "Digital Commerce API is running"
        );
    }

    // Protected API
    @GetMapping("/test/profile")
    public Map<String, Object> profile(
            @AuthenticationPrincipal Jwt jwt) {

        return Map.of(
                "message", "Authentication successful",
                "userId", jwt.getSubject(),
                "issuer", jwt.getIssuer().toString()
        );
    }
}
