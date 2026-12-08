package com.foodgravity.customer.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class FoodResponse {

    private Long foodId;

    private String name;

    private String description;

    private BigDecimal price;

    private String imageUrl;

    private boolean vegetarian;

    private boolean available;

    private Integer preparationTime;

    private Long categoryId;
    private Double averageRating;

    private Integer totalReviews;
    private String categoryName;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}