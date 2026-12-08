package com.foodgravity.customer.service;

import java.util.List;

import com.foodgravity.customer.dto.request.FoodReviewRequest;
import com.foodgravity.customer.dto.response.FoodReviewResponse;

public interface FoodReviewService {

    // Submit a new food review
    FoodReviewResponse addReview(String email, Long foodId, FoodReviewRequest request);

    // Get all reviews for a particular food
    List<FoodReviewResponse> getFoodReviews(Long foodId);

    // Get the logged-in customer's review for a particular food
    FoodReviewResponse getMyReview(String email, Long foodId);

    // Update an existing review
    FoodReviewResponse updateReview(String email, Long reviewId, FoodReviewRequest request);

    // Delete an existing review
    void deleteReview(String email, Long reviewId);
}