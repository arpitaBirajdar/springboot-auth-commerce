package org.techpulse.regloginesldemo.services;

import com.commercetools.api.client.ApiRoot;
import com.commercetools.api.client.ProjectApiRoot;
import com.commercetools.api.models.customer.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.techpulse.regloginesldemo.dto.RegisterRequest;
import org.techpulse.regloginesldemo.dto.RegisterResponse;

@Service
@RequiredArgsConstructor
public class CommercetoolsCustomerService {

    private final ApiRoot apiRoot;

    public RegisterResponse createCustomerProfile(
            String customerId,
            RegisterRequest request) {

        CustomerSetCustomFieldAction firstNameAction =
                CustomerSetCustomFieldAction.builder()
                        .name("firstName")
                        .value(request.getFirstName())
                        .build();

        CustomerSetCustomFieldAction lastNameAction =
                CustomerSetCustomFieldAction.builder()
                        .name("lastName")
                        .value(request.getLastName())
                        .build();

        CustomerSetCustomFieldAction address1Action =
                CustomerSetCustomFieldAction.builder()
                        .name("address1")
                        .value(request.getAddress1())
                        .build();
        CustomerSetCustomFieldAction address2Action =
                CustomerSetCustomFieldAction.builder()
                        .name("address2")
                        .value(request.getAddress2())
                        .build();
        CustomerSetCustomFieldAction zipCodeAction =
                CustomerSetCustomFieldAction.builder()
                        .name("zipCode")
                        .value(request.getZipCode())
                        .build();

        CustomerSetCustomFieldAction emailAction =
                CustomerSetCustomFieldAction.builder()
                        .name("email")
                        .value(request.getEmail())
                        .build();

        return null;
    }
}
