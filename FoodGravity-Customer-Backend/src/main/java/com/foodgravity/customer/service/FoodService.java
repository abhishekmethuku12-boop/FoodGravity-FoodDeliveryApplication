package com.foodgravity.customer.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;

import com.foodgravity.customer.dto.request.FoodRequest;
import com.foodgravity.customer.dto.response.FoodResponse;

public interface FoodService {

    FoodResponse createFood(FoodRequest request);

    FoodResponse updateFood(Long id, FoodRequest request);

    void deleteFood(Long id);

    List<FoodResponse> getAllAvailableFoods();

    FoodResponse getFoodById(Long id);

    List<FoodResponse> getFoodsByCategory(Long categoryId);

    // Search and filter foods
    Page<FoodResponse> searchFoods(
            String keyword,
            Long categoryId,
            Boolean vegetarian,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean available,
            String sortBy,
            String direction,
            int page,
            int size
    );
}