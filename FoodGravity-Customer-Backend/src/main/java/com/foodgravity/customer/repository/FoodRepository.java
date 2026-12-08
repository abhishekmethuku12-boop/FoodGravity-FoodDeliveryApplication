package com.foodgravity.customer.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.foodgravity.customer.entity.Food;

public interface FoodRepository extends JpaRepository<Food, Long>,
        JpaSpecificationExecutor<Food> {

    // Find food by name
    Optional<Food> findByName(String name);

    // Check whether food name already exists
    boolean existsByName(String name);

    // Get all available food items
    List<Food> findByAvailableTrue();

    // Get food items belonging to a category
    List<Food> findByCategoryId(Long categoryId);

    // Get available food items belonging to a category
    List<Food> findByCategoryIdAndAvailableTrue(Long categoryId);

    // Get all food items sorted by name
    List<Food> findAllByOrderByNameAsc();
}