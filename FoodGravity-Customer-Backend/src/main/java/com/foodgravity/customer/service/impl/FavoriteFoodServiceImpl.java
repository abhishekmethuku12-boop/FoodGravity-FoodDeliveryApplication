package com.foodgravity.customer.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.response.FoodResponse;
import com.foodgravity.customer.entity.FavoriteFood;
import com.foodgravity.customer.entity.Food;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.repository.FavoriteFoodRepository;
import com.foodgravity.customer.repository.FoodRepository;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.FavoriteFoodService;

@Service
@Transactional
public class FavoriteFoodServiceImpl implements FavoriteFoodService {

    private final FavoriteFoodRepository favoriteFoodRepository;
    private final FoodRepository foodRepository;
    private final UserRepository userRepository;

    public FavoriteFoodServiceImpl(
            FavoriteFoodRepository favoriteFoodRepository,
            FoodRepository foodRepository,
            UserRepository userRepository) {

        this.favoriteFoodRepository = favoriteFoodRepository;
        this.foodRepository = foodRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void addFavorite(Long customerId, Long foodId) {

        if (favoriteFoodRepository.existsByCustomerIdAndFoodId(customerId, foodId)) {
            throw new RuntimeException("This food is already in your favorites.");
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found."));

        Food food = foodRepository.findById(foodId)
                .orElseThrow(() -> new RuntimeException("Food not found."));

        FavoriteFood favoriteFood = new FavoriteFood();
        favoriteFood.setCustomer(customer);
        favoriteFood.setFood(food);

        favoriteFoodRepository.save(favoriteFood);
    }

    @Override
    public void removeFavorite(Long customerId, Long foodId) {

        FavoriteFood favoriteFood = favoriteFoodRepository
                .findByCustomerIdAndFoodId(customerId, foodId)
                .orElseThrow(() -> new RuntimeException("Favorite food not found."));

        favoriteFoodRepository.delete(favoriteFood);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FoodResponse> getFavoriteFoods(Long customerId) {

        return favoriteFoodRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(favorite -> mapToFoodResponse(favorite.getFood()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavorite(Long customerId, Long foodId) {

        return favoriteFoodRepository.existsByCustomerIdAndFoodId(customerId, foodId);
    }

    @Override
    @Transactional(readOnly = true)
    public long getFavoriteCount(Long customerId) {

        return favoriteFoodRepository.countByCustomerId(customerId);
    }

    private FoodResponse mapToFoodResponse(Food food) {

        FoodResponse response = new FoodResponse();

        response.setFoodId(food.getId());
        response.setName(food.getName());
        response.setDescription(food.getDescription());
        response.setPrice(food.getPrice());
        response.setImageUrl(food.getImageUrl());
        response.setVegetarian(food.isVegetarian());
        response.setAvailable(food.isAvailable());
        response.setPreparationTime(food.getPreparationTime());

        if (food.getCategory() != null) {
            response.setCategoryId(food.getCategory().getId());
            response.setCategoryName(food.getCategory().getName());
        }

        response.setAverageRating(food.getAverageRating());
        response.setTotalReviews(food.getTotalReviews());
        response.setCreatedAt(food.getCreatedAt());
        response.setUpdatedAt(food.getUpdatedAt());

        return response;
    }
}