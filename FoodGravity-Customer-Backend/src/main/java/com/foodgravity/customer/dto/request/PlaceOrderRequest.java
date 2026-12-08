package com.foodgravity.customer.dto.request;

import com.foodgravity.customer.entity.PaymentMethod;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class PlaceOrderRequest {

    @NotNull(message = "Delivery address ID is required.")
    private Long addressId;

    @NotNull(message = "Payment method is required.")
    private PaymentMethod paymentMethod;

    @Size(max = 500, message = "Special instructions cannot exceed 500 characters.")
    private String specialInstructions;
}