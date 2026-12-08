package com.foodgravity.customer.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.response.FoodResponse;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.service.FavoriteFoodService;

@RestController
@RequestMapping("/api/v1/favorites")
public class FavoriteFoodController {

    private final FavoriteFoodService favoriteFoodService;
    private final UserRepository userRepository;

    public FavoriteFoodController(
            FavoriteFoodService favoriteFoodService,
            UserRepository userRepository) {

        this.favoriteFoodService = favoriteFoodService;
        this.userRepository = userRepository;
    }

    private Long getCurrentCustomerId() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        User customer = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Customer not found."));

        return customer.getId();
    }

    // Add food to favorites
    @PostMapping("/{foodId}")
    public ResponseEntity<ApiResponse<Void>> addFavorite(
            @PathVariable Long foodId) {

        Long customerId = getCurrentCustomerId();

        favoriteFoodService.addFavorite(customerId, foodId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Food added to favorites successfully.",
                        null,
                        LocalDateTime.now()));
    }

    // Get all favorite foods
    @GetMapping
    public ResponseEntity<ApiResponse<List<FoodResponse>>> getFavoriteFoods() {

        Long customerId = getCurrentCustomerId();

        List<FoodResponse> favorites =
                favoriteFoodService.getFavoriteFoods(customerId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Favorite foods retrieved successfully.",
                        favorites,
                        LocalDateTime.now()));
    }

    // Remove food from favorites
    @DeleteMapping("/{foodId}")
    public ResponseEntity<ApiResponse<Void>> removeFavorite(
            @PathVariable Long foodId) {

        Long customerId = getCurrentCustomerId();

        favoriteFoodService.removeFavorite(customerId, foodId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Food removed from favorites successfully.",
                        null,
                        LocalDateTime.now()));
    }

    // Check whether food is a favorite
    @GetMapping("/{foodId}/check")
    public ResponseEntity<ApiResponse<Boolean>> isFavorite(
            @PathVariable Long foodId) {

        Long customerId = getCurrentCustomerId();

        boolean favorite =
                favoriteFoodService.isFavorite(customerId, foodId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Favorite status retrieved successfully.",
                        favorite,
                        LocalDateTime.now()));
    }

    // Get favorite count
    @GetMapping("/count")
    public ResponseEntity<ApiResponse<Long>> getFavoriteCount() {

        Long customerId = getCurrentCustomerId();

        long count = favoriteFoodService.getFavoriteCount(customerId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Favorite count retrieved successfully.",
                        count,
                        LocalDateTime.now()));
    }
}