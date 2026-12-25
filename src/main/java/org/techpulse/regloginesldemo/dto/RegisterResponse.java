package org.techpulse.regloginesldemo.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponse {

    private String message;
    private String email;
    private String auth0UserId;
    private String commerceUserId;
}
