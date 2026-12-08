package com.foodgravity.customer.service;

import java.util.List;

import com.foodgravity.customer.dto.response.FoodResponse;

public interface FavoriteFoodService {

    // Add a food to customer's favorites
    void addFavorite(Long customerId, Long foodId);

    // Remove a food from customer's favorites
    void removeFavorite(Long customerId, Long foodId);

    // Get all favorite foods of a customer
    List<FoodResponse> getFavoriteFoods(Long customerId);

    // Check whether a food is already a favorite
    boolean isFavorite(Long customerId, Long foodId);

    // Get total number of favorite foods
    long getFavoriteCount(Long customerId);
}