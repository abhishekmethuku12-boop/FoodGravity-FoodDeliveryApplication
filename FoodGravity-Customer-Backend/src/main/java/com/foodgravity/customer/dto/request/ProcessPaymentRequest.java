package com.foodgravity.customer.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class ProcessPaymentRequest {

    @NotNull(message = "Payment result is required")
    private Boolean successful;

}