package com.foodgravity.customer.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FoodReviewResponse {

    private Long reviewId;

    private Long foodId;

    private String foodName;

    private Long customerId;

    private String customerName;

    private Integer rating;

    private String review;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}