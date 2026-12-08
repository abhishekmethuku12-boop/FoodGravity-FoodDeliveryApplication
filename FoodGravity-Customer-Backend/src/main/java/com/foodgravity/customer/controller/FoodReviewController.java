package com.foodgravity.customer.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.request.FoodReviewRequest;
import com.foodgravity.customer.dto.response.FoodReviewResponse;
import com.foodgravity.customer.service.FoodReviewService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FoodReviewController {

    private final FoodReviewService foodReviewService;

    // Add a new food review
    @PostMapping("/foods/{foodId}/reviews")
    public ResponseEntity<FoodReviewResponse> addReview(
            @PathVariable Long foodId,
            @Valid @RequestBody FoodReviewRequest request,
            Authentication authentication) {

        FoodReviewResponse response = foodReviewService.addReview(
                authentication.getName(),
                foodId,
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all reviews for a food
    @GetMapping("/foods/{foodId}/reviews")
    public ResponseEntity<List<FoodReviewResponse>> getFoodReviews(
            @PathVariable Long foodId) {

        List<FoodReviewResponse> reviews =
                foodReviewService.getFoodReviews(foodId);

        return ResponseEntity.ok(reviews);
    }

    // Get logged-in customer's review
    @GetMapping("/foods/{foodId}/reviews/me")
    public ResponseEntity<FoodReviewResponse> getMyReview(
            @PathVariable Long foodId,
            Authentication authentication) {

        FoodReviewResponse response = foodReviewService.getMyReview(
                authentication.getName(),
                foodId
        );

        return ResponseEntity.ok(response);
    }

    // Update an existing review
    @PutMapping("/reviews/{reviewId}")
    public ResponseEntity<FoodReviewResponse> updateReview(
            @PathVariable Long reviewId,
            @Valid @RequestBody FoodReviewRequest request,
            Authentication authentication) {

        FoodReviewResponse response = foodReviewService.updateReview(
                authentication.getName(),
                reviewId,
                request
        );

        return ResponseEntity.ok(response);
    }

    // Delete an existing review
    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long reviewId,
            Authentication authentication) {

        foodReviewService.deleteReview(
                authentication.getName(),
                reviewId
        );

        return ResponseEntity.noContent().build();
    }
}