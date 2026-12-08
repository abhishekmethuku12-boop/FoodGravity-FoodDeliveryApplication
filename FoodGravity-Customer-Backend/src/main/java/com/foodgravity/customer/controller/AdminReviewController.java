package com.foodgravity.customer.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodgravity.customer.dto.response.AdminReviewResponse;
import com.foodgravity.customer.service.AdminReviewService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/reviews")
@RequiredArgsConstructor
public class AdminReviewController {

    private final AdminReviewService adminReviewService;

    // Get all reviews
    @GetMapping
    public ResponseEntity<List<AdminReviewResponse>> getAllReviews() {

        return ResponseEntity.ok(adminReviewService.getAllReviews());
    }

    // Get review by food ID
    @GetMapping("/food/{foodId}")
    public ResponseEntity<List<AdminReviewResponse>> getReviewsByFoodId(
            @PathVariable Long foodId) {

        return ResponseEntity.ok(
                adminReviewService.getReviewsByFoodId(foodId));
    }

    // Get reviews by customer ID
    @GetMapping("/customer/{userId}")
    public ResponseEntity<List<AdminReviewResponse>> getReviewsByCustomerId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                adminReviewService.getReviewsByCustomerId(userId));
    }

    // Delete review
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long reviewId) {

        adminReviewService.deleteReview(reviewId);

        return ResponseEntity.noContent().build();
    }
}