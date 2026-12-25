package org.techpulse.regloginesldemo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiSuccessResponse {
    private String auth0Id;
    private String commerceId;
    private String message;
    private Object requestName;
}
