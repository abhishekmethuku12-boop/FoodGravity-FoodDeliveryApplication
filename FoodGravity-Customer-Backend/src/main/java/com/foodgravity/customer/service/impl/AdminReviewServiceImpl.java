package com.foodgravity.customer.service.impl;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.response.AdminReviewResponse;
import com.foodgravity.customer.entity.Food;
import com.foodgravity.customer.entity.FoodReview;
import com.foodgravity.customer.repository.FoodRepository;
import com.foodgravity.customer.repository.FoodReviewRepository;
import com.foodgravity.customer.service.AdminReviewService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminReviewServiceImpl implements AdminReviewService {

    private final FoodReviewRepository foodReviewRepository;
    private final FoodRepository foodRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AdminReviewResponse> getAllReviews() {

        return foodReviewRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(
                        FoodReview::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminReviewResponse> getReviewsByFoodId(Long foodId) {

        return foodReviewRepository
                .findByFoodIdOrderByCreatedAtDesc(foodId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminReviewResponse> getReviewsByCustomerId(Long userId) {

        return foodReviewRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public void deleteReview(Long reviewId) {

        FoodReview review = foodReviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Review not found."));

        Food food = review.getFood();

        foodReviewRepository.delete(review);

        List<FoodReview> remainingReviews =
                foodReviewRepository.findByFoodIdOrderByCreatedAtDesc(
                        food.getId());

        int totalReviews = remainingReviews.size();

        double averageRating = remainingReviews.stream()
                .mapToInt(FoodReview::getRating)
                .average()
                .orElse(0.0);

        food.setTotalReviews(totalReviews);
        food.setAverageRating(averageRating);

        foodRepository.save(food);
    }

    private AdminReviewResponse mapToResponse(FoodReview review) {

        return new AdminReviewResponse(
                review.getId(),
                review.getUser().getId(),
                review.getUser().getFullName(),
                review.getFood().getId(),
                review.getFood().getName(),
                review.getRating(),
                review.getReview(),
                review.getCreatedAt()
        );
    }
}