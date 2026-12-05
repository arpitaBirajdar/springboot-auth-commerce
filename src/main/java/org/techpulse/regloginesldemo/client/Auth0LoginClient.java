package org.techpulse.regloginesldemo.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class Auth0LoginClient {

    private final RestClient restClient;

    @Value("${auth0.domain}")
    private String domain;

    @Value("${auth0.login.client-id}")
    private String clientId;

    @Value("${auth0.login.client-secret}")
    private String clientSecret;

    @Value("${auth0.login.audience}")
    private String audience;

    public Auth0LoginClient(RestClient.Builder builder) {
        this.restClient = builder.build();
    }


    // Login user with email and password

    public Map<String, Object> login(
            String email, String password) {

        MultiValueMap<String, String> body =
                new LinkedMultiValueMap<>();

        body.add("grant_type", "password");
        body.add("username", email);
        body.add("password", password);
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("audience", audience);
        body.add("scope",
                "openid profile email offline_access read:profile update:profile");
        body.add("connection", "Digital-Commerce-Users");

        return restClient.post()
                .uri(domain + "/oauth/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(body)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public Map<String, Object> getUserInfo(String accessToken) {

        return restClient.get()
                .uri(domain + "/userinfo")
                .headers(headers ->
                        headers.setBearerAuth(accessToken))
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}