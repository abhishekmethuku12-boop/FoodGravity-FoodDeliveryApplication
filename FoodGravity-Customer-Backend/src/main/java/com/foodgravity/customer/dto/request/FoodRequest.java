package com.foodgravity.customer.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class FoodRequest {

    @NotBlank(message = "Food name is required.")
    @Size(max = 150, message = "Food name cannot exceed 150 characters.")
    private String name;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters.")
    private String description;

    @NotNull(message = "Food price is required.")
    @DecimalMin(value = "0.01", message = "Food price must be greater than zero.")
    private BigDecimal price;

    @Size(max = 500, message = "Image URL cannot exceed 500 characters.")
    private String imageUrl;

    private boolean vegetarian;

    @NotNull(message = "Preparation time is required.")
    @Positive(message = "Preparation time must be greater than zero.")
    private Integer preparationTime;

    @NotNull(message = "Category ID is required.")
    @Positive(message = "Category ID must be valid.")
    private Long categoryId;
}