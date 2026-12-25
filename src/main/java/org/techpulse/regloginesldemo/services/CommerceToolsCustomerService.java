package org.techpulse.regloginesldemo.services;

import com.commercetools.api.client.ProjectApiRoot;
import com.commercetools.api.models.customer.Customer;
import com.commercetools.api.models.customer.CustomerDraft;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Base64;

@Service
public class CommerceToolsCustomerService {

    private final ProjectApiRoot commerceToolsClient;

    public CommerceToolsCustomerService(
            ProjectApiRoot commerceToolsClient) {
        this.commerceToolsClient = commerceToolsClient;
    }

    public Customer createCustomer(
            String email,
            String firstName,
            String lastName) {

        String generatedPassword = generatePassword();

        CustomerDraft customerDraft =
                CustomerDraft.builder()
                        .email(email)
                        .password(generatedPassword)
                        .firstName(firstName)
                        .lastName(lastName)
                        .build();

        return commerceToolsClient
                .customers()
                .post(customerDraft)
                .executeBlocking()
                .getBody()
                .getCustomer();
    }

    private String generatePassword() {

        byte[] randomBytes = new byte[32];

        new SecureRandom().nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }
}