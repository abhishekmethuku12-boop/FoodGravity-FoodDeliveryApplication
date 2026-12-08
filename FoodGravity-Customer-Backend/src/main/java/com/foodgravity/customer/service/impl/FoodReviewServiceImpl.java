package com.foodgravity.customer.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.FoodReviewRequest;
import com.foodgravity.customer.dto.response.FoodReviewResponse;
import com.foodgravity.customer.entity.Food;
import com.foodgravity.customer.entity.FoodReview;
import com.foodgravity.customer.entity.OrderStatus;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.FoodRepository;
import com.foodgravity.customer.repository.FoodReviewRepository;
import com.foodgravity.customer.repository.OrderItemRepository;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.FoodReviewService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class FoodReviewServiceImpl implements FoodReviewService {

    private final FoodReviewRepository foodReviewRepository;
    private final FoodRepository foodRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;

    // Add a new review
    @Override
    public FoodReviewResponse addReview(
            String email,
            Long foodId,
            FoodReviewRequest request) {

        User user = getUser(email);
        Food food = getFood(foodId);

        // Check whether the customer has already reviewed this food
        if (foodReviewRepository.existsByUserIdAndFoodId(user.getId(), foodId)) {
            throw new IllegalArgumentException(
                    "You have already reviewed this food.");
        }

        // Verify that the customer purchased and received this food
        boolean purchased = orderItemRepository.existsDeliveredPurchaseByFoodAndCustomer(
                foodId,
                user.getId(),
                OrderStatus.DELIVERED
        );

        if (!purchased) {
            throw new IllegalArgumentException(
                    "You can review only food from delivered orders.");
        }

        FoodReview foodReview = new FoodReview();

        foodReview.setUser(user);
        foodReview.setFood(food);
        foodReview.setRating(request.getRating());
        foodReview.setReview(request.getReview());

        foodReviewRepository.saveAndFlush(foodReview);

        // Update food rating details
        updateFoodRating(food);

        return mapToResponse(foodReview);
    }

    // Get all reviews for a food
    @Override
    @Transactional(readOnly = true)
    public List<FoodReviewResponse> getFoodReviews(Long foodId) {

        getFood(foodId);

        return foodReviewRepository
                .findByFoodIdOrderByCreatedAtDesc(foodId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get the logged-in customer's review
    @Override
    @Transactional(readOnly = true)
    public FoodReviewResponse getMyReview(String email, Long foodId) {

        User user = getUser(email);
        getFood(foodId);

        FoodReview review = foodReviewRepository
                .findByUserIdAndFoodId(user.getId(), foodId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "You have not reviewed this food."));

        return mapToResponse(review);
    }

    // Update an existing review
    @Override
    public FoodReviewResponse updateReview(
            String email,
            Long reviewId,
            FoodReviewRequest request) {

        User user = getUser(email);

        FoodReview review = foodReviewRepository
                .findByIdAndUserId(reviewId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review not found."));

        review.setRating(request.getRating());
        review.setReview(request.getReview());

        foodReviewRepository.saveAndFlush(review);

        // Recalculate food rating
        updateFoodRating(review.getFood());

        return mapToResponse(review);
    }

    // Delete an existing review
    @Override
    public void deleteReview(String email, Long reviewId) {

        User user = getUser(email);

        FoodReview review = foodReviewRepository
                .findByIdAndUserId(reviewId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review not found."));

        Food food = review.getFood();

        foodReviewRepository.delete(review);
        foodReviewRepository.flush();

        // Recalculate food rating
        updateFoodRating(food);
    }

    // Find customer by email
    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found."));
    }

    // Find food by ID
    private Food getFood(Long foodId) {

        return foodRepository.findById(foodId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Food not found."));
    }

    // Recalculate average rating and total reviews
    private void updateFoodRating(Food food) {

        List<FoodReview> reviews = foodReviewRepository
                .findByFoodIdOrderByCreatedAtDesc(food.getId());

        int totalReviews = reviews.size();

        double averageRating = 0.0;

        if (totalReviews > 0) {

            int totalRating = reviews.stream()
                    .mapToInt(FoodReview::getRating)
                    .sum();

            averageRating = (double) totalRating / totalReviews;
        }

        food.setAverageRating(averageRating);
        food.setTotalReviews(totalReviews);

        foodRepository.save(food);
    }

    // Convert entity into response DTO
    private FoodReviewResponse mapToResponse(FoodReview review) {

        FoodReviewResponse response = new FoodReviewResponse();

        response.setReviewId(review.getId());
        response.setFoodId(review.getFood().getId());
        response.setFoodName(review.getFood().getName());
        response.setCustomerId(review.getUser().getId());
        response.setCustomerName(review.getUser().getFullName());
        response.setRating(review.getRating());
        response.setReview(review.getReview());
        response.setCreatedAt(review.getCreatedAt());
        response.setUpdatedAt(review.getUpdatedAt());

        return response;
    }
}