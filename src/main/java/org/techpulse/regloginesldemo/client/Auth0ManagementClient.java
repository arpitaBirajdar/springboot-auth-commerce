package org.techpulse.regloginesldemo.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class Auth0ManagementClient {

    private final RestClient restClient;

    private final String domain;
    private final String audience;
    private final String clientId;
    private final String clientSecret;
    private final String databaseConnection;

    private String cachedToken;
    private long tokenExpiryTime;

    public Auth0ManagementClient(
            RestClient.Builder builder,
            @Value("${auth0.domain}") String domain,
            @Value("${auth0.management-audience}") String audience,
            @Value("${auth0.client-id}") String clientId,
            @Value("${auth0.client-secret}") String clientSecret,
            @Value("${auth0.database-connection}") String databaseConnection) {

        this.restClient = builder.build();
        this.domain = domain;
        this.audience = audience;
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.databaseConnection = databaseConnection;
    }

    // Get Management API access token
    private synchronized String getManagementToken() {

        if (cachedToken != null &&
                System.currentTimeMillis() < tokenExpiryTime) {
            return cachedToken;
        }

        MultiValueMap<String, String> request =
                new LinkedMultiValueMap<>();

        request.add("grant_type", "client_credentials");
        request.add("client_id", clientId);
        request.add("client_secret", clientSecret);
        request.add("audience", audience);

        System.out.println("Auth0 domain: " + domain);
        System.out.println("Management audience: " + audience);

        System.out.println("Client ID configured: "
                + (clientId != null && !clientId.isBlank()));

        System.out.println("Client secret configured: "
                + (clientSecret != null && !clientSecret.isBlank()));

        TokenResponse response = restClient.post()
                .uri(domain + "/oauth/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(request)
                .retrieve()
                .body(TokenResponse.class);

        if (response == null || response.accessToken() == null) {
            throw new IllegalStateException(
                    "Unable to obtain Auth0 Management API token");
        }

        cachedToken = response.accessToken();

        // Refresh token 60 seconds before actual expiry
        tokenExpiryTime = System.currentTimeMillis()
                + (response.expiresIn() - 60) * 1000L;

        return cachedToken;
    }

    // Create customer in Auth0
    public String createUser(
            String firstName,
            String lastName,
            String email,
            String password) {

        String token = getManagementToken();


        System.out.println("Auth0management -token created ");
        Auth0CreateUserRequest request = new Auth0CreateUserRequest(
                databaseConnection,
                email,
                password,
                firstName,
                lastName,
                firstName + " " + lastName
        );

        Auth0UserResponse response = restClient.post()
                .uri(domain + "/api/v2/users")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token)
                .body(request)
                .retrieve()
                .body(Auth0UserResponse.class);



        System.out.println("Auth0 user created: " + response.userId());


        if (response == null || response.userId() == null) {
            throw new IllegalStateException(
                    "Auth0 did not return a user ID");
        }

        return response.userId();
    }


    // verify customer in Auth0
    public String loginUser(String email, String password){


        return "";
    }

    private record TokenResponse(
            @JsonProperty("access_token") String accessToken,
            @JsonProperty("expires_in") long expiresIn
    ) {}

    private record Auth0CreateUserRequest(
            String connection,
            String email,
            String password,
            @JsonProperty("given_name") String firstName,
            @JsonProperty("family_name") String lastName,
            String name
    ) {}

    private record Auth0UserResponse(
            @JsonProperty("user_id") String userId
    ) {}
}