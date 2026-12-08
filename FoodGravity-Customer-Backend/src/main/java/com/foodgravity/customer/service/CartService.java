package com.foodgravity.customer.service;

import com.foodgravity.customer.dto.request.AddToCartRequest;
import com.foodgravity.customer.dto.request.UpdateCartItemRequest;
import com.foodgravity.customer.dto.response.CartResponse;

public interface CartService {

    // Add food to cart
    CartResponse addToCart(String email, AddToCartRequest request);

    // Get customer's cart
    CartResponse getMyCart(String email);

    // Update cart item quantity
    CartResponse updateCartItem(
            String email,
            Long cartItemId,
            UpdateCartItemRequest request);

    // Remove individual item
    CartResponse removeCartItem(String email, Long cartItemId);

    // Remove all items from cart
    void clearCart(String email);

}