package com.foodgravity.customer.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodgravity.customer.entity.FoodReview;

public interface FoodReviewRepository extends JpaRepository<FoodReview, Long> {

    // Get all reviews for a particular food
    List<FoodReview> findByFoodIdOrderByCreatedAtDesc(Long foodId);

    // Check whether a customer has already reviewed a food
    boolean existsByUserIdAndFoodId(Long userId, Long foodId);

    // Find a customer's review for a particular food
    Optional<FoodReview> findByUserIdAndFoodId(Long userId, Long foodId);

    // Find a review belonging to a particular customer
    Optional<FoodReview> findByIdAndUserId(Long reviewId, Long userId);

    // Count total reviews for a food
    long countByFoodId(Long foodId);
    
 // Get all reviews written by a particular customer
    List<FoodReview> findByUserIdOrderByCreatedAtDesc(Long userId);
}