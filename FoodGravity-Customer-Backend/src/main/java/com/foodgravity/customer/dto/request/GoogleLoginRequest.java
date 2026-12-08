package com.foodgravity.customer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class GoogleLoginRequest {

    @NotBlank(message = "Google ID token is required")
    private String idToken;

    @Pattern(
        regexp = "^[6-9]\\d{9}$",
        message = "Please enter a valid 10-digit Indian mobile number"
    )
    private String mobileNumber;
}