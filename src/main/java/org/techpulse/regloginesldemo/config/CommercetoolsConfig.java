import com.commercetools.api.client.ProjectApiRoot;
import com.commercetools.api.client.ApiRootBuilder;
import com.commercetools.api.defaultconfig.ServiceRegion;
import com.commercetools.api.defaultconfig.ClientCredentials;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommercetoolsConfig {

    @Bean
    public ProjectApiRoot commercetoolsClient() {

        String clientId = System.getenv("CTP_CLIENT_ID");
        String clientSecret = System.getenv("CTP_CLIENT_SECRET");
        String projectKey = System.getenv("CTP_PROJECT_KEY");

        return ApiRootBuilder.of()
                .defaultClient(
                        ClientCredentials.of()
                                .withClientId(clientId)
                                .withClientSecret(clientSecret)
                                .build(),
                        ServiceRegion.GCP_EUROPE_WEST1
                )
                .build(projectKey);
    }
}