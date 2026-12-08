package com.foodgravity.customer.dto.response;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class OrderItemResponse {

    private Long orderItemId;

    private Long foodId;

    private String foodName;

    private String imageUrl;

    private Integer quantity;

    private BigDecimal unitPrice;

    private BigDecimal itemTotal;
}