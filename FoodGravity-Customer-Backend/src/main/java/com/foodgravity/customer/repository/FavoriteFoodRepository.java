package com.foodgravity.customer.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodgravity.customer.entity.FavoriteFood;

public interface FavoriteFoodRepository
        extends JpaRepository<FavoriteFood, Long> {

    // Get all favorite foods of a customer
    List<FavoriteFood> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    // Check whether a food is already in customer's favorites
    boolean existsByCustomerIdAndFoodId(Long customerId, Long foodId);

    // Find a specific favorite food belonging to a customer
    Optional<FavoriteFood> findByCustomerIdAndFoodId(Long customerId, Long foodId);

    // Remove a favorite food
    void deleteByCustomerIdAndFoodId(Long customerId, Long foodId);

    // Count customer's favorite foods
    long countByCustomerId(Long customerId);
}