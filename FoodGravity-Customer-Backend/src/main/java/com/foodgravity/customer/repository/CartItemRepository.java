package com.foodgravity.customer.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodgravity.customer.entity.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    // Get all items belonging to a particular cart
    List<CartItem> findByCartId(Long cartId);

    // Find a particular food item inside a cart
    Optional<CartItem> findByCartIdAndFoodId(Long cartId, Long foodId);

    // Check whether a food item already exists in a cart
    boolean existsByCartIdAndFoodId(Long cartId, Long foodId);

    // Count the number of different items in a cart
    long countByCartId(Long cartId);

    // Remove all items from a particular cart
    void deleteByCartId(Long cartId);
}