package com.foodgravity.customer.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.dto.response.FoodResponse;
import com.foodgravity.customer.service.FoodService;

@RestController
@RequestMapping("/api/v1/foods")
public class FoodController {

    private final FoodService foodService;

    public FoodController(FoodService foodService) {
        this.foodService = foodService;
    }

    // Get all available food items
    @GetMapping
    public ResponseEntity<ApiResponse<List<FoodResponse>>> getAllAvailableFoods() {

        List<FoodResponse> foods = foodService.getAllAvailableFoods();

        ApiResponse<List<FoodResponse>> response = new ApiResponse<>(
                true,
                "Food items retrieved successfully.",
                foods,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Get food item by ID
    @GetMapping("/{foodId}")
    public ResponseEntity<ApiResponse<FoodResponse>> getFoodById(
            @PathVariable Long foodId) {

        FoodResponse food = foodService.getFoodById(foodId);

        ApiResponse<FoodResponse> response = new ApiResponse<>(
                true,
                "Food item retrieved successfully.",
                food,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Get food items by category
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<ApiResponse<List<FoodResponse>>> getFoodsByCategory(
            @PathVariable Long categoryId) {

        List<FoodResponse> foods = foodService.getFoodsByCategory(categoryId);

        ApiResponse<List<FoodResponse>> response = new ApiResponse<>(
                true,
                "Food items retrieved successfully.",
                foods,
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<FoodResponse>>> searchFoods(

            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean vegetarian,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean available,

            @RequestParam(required = false, defaultValue = "name") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String direction,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<FoodResponse> foods = foodService.searchFoods(
                keyword,
                categoryId,
                vegetarian,
                minPrice,
                maxPrice,
                available,
                sortBy,
                direction,
                page,
                size
        );

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Foods retrieved successfully.",
                        foods,
                        LocalDateTime.now()
                )
        );
    }
}