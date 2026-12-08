package com.foodgravity.customer.controller;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodgravity.customer.dto.request.AddToCartRequest;
import com.foodgravity.customer.dto.request.UpdateCartItemRequest;
import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.dto.response.CartResponse;
import com.foodgravity.customer.service.CartService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Add food to cart
    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartResponse>> addToCart(
            Authentication authentication,
            @Valid @RequestBody AddToCartRequest request) {

        CartResponse response = cartService.addToCart(
                authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Food item added to cart successfully.",
                        response,
                        LocalDateTime.now()));
    }

    // Get customer's cart
    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getMyCart(
            Authentication authentication) {

        CartResponse response = cartService.getMyCart(
                authentication.getName());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart retrieved successfully.",
                        response,
                        LocalDateTime.now()));
    }

    // Update cart item quantity
    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateCartItem(
            Authentication authentication,
            @PathVariable Long cartItemId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        CartResponse response = cartService.updateCartItem(
                authentication.getName(),
                cartItemId,
                request);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart item quantity updated successfully.",
                        response,
                        LocalDateTime.now()));
    }

    // Remove individual item
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeCartItem(
            Authentication authentication,
            @PathVariable Long cartItemId) {

        CartResponse response = cartService.removeCartItem(
                authentication.getName(),
                cartItemId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart item removed successfully.",
                        response,
                        LocalDateTime.now()));
    }

    // Clear entire cart
    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse<Void>> clearCart(
            Authentication authentication) {

        cartService.clearCart(authentication.getName());

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Cart cleared successfully.",
                        null,
                        LocalDateTime.now()));
    }
}