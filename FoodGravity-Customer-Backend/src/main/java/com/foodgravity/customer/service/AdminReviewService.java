package com.foodgravity.customer.service;

import java.util.List;

import com.foodgravity.customer.dto.response.AdminReviewResponse;

public interface AdminReviewService {

    List<AdminReviewResponse> getAllReviews();

    List<AdminReviewResponse> getReviewsByFoodId(Long foodId);

    List<AdminReviewResponse> getReviewsByCustomerId(Long userId);

    void deleteReview(Long reviewId);
}