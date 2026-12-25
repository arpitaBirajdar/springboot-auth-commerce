package org.techpulse.regloginesldemo.config;

import com.commercetools.api.client.ProjectApiRoot;
import com.commercetools.api.defaultconfig.ApiRootBuilder;
import com.commercetools.api.defaultconfig.ServiceRegion;
import io.vrap.rmf.base.client.oauth2.ClientCredentials;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommerceToolsConfig {

    @Value("${commercetools.client-id}")
    private String clientId;

    @Value("${commercetools.client-secret}")
    private String clientSecret;

    @Value("${commercetools.project-key}")
    private String projectKey;

    @Value("${commercetools.region}")
    private String region;

    @Bean
    public ProjectApiRoot commerceToolsClient() {

        ClientCredentials credentials =
                ClientCredentials.of()
                        .withClientId(clientId)
                        .withClientSecret(clientSecret)
                        .build();

        ServiceRegion serviceRegion =
                ServiceRegion.valueOf(region);

        return ApiRootBuilder.of()
                .defaultClient(credentials, serviceRegion)
                .build(projectKey);
    }
}