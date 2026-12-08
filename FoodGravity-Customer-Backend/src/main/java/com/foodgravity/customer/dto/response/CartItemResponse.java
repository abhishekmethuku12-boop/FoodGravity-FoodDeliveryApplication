package com.foodgravity.customer.dto.response;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class CartItemResponse {

    private Long cartItemId;

    private Long foodId;

    private String foodName;

    private String imageUrl;

    private BigDecimal unitPrice;

    private Integer quantity;

    private BigDecimal itemTotal;

    private boolean vegetarian;

    private boolean available;
}