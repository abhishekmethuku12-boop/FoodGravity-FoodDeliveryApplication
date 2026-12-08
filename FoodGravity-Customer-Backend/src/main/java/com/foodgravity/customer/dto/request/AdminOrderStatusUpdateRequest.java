package com.foodgravity.customer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminOrderStatusUpdateRequest {

    @NotBlank(message = "Order status is required.")
    @Pattern(
        regexp = "PLACED|CONFIRMED|PREPARING|READY_FOR_PICKUP|OUT_FOR_DELIVERY|DELIVERED|CANCELLED",
        message = "Invalid order status."
    )
    private String orderStatus;
}