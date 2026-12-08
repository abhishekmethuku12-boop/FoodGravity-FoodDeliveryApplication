package com.foodgravity.customer.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodgravity.customer.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {

    // Find a customer's cart using their user ID
    Optional<Cart> findByUserId(Long userId);

    // Check whether a customer already has a cart
    boolean existsByUserId(Long userId);
}