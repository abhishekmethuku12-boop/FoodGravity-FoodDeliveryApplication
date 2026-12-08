package com.foodgravity.customer.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.AddToCartRequest;
import com.foodgravity.customer.dto.request.UpdateCartItemRequest;
import com.foodgravity.customer.dto.response.CartItemResponse;
import com.foodgravity.customer.dto.response.CartResponse;
import com.foodgravity.customer.entity.Cart;
import com.foodgravity.customer.entity.CartItem;
import com.foodgravity.customer.entity.Coupon;
import com.foodgravity.customer.entity.CouponApplicationType;
import com.foodgravity.customer.entity.CouponEligibilityType;
import com.foodgravity.customer.entity.DiscountType;
import com.foodgravity.customer.entity.Food;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.CartItemRepository;
import com.foodgravity.customer.repository.CartRepository;
import com.foodgravity.customer.repository.CouponRepository;
import com.foodgravity.customer.repository.FoodRepository;
import com.foodgravity.customer.repository.OrderRepository;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.CartService;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final FoodRepository foodRepository;
    private final UserRepository userRepository;
    private final CouponRepository couponRepository;
    private final OrderRepository orderRepository;

    public CartServiceImpl(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            FoodRepository foodRepository,
            UserRepository userRepository,
            CouponRepository couponRepository,
            OrderRepository orderRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.foodRepository = foodRepository;
        this.userRepository = userRepository;
        this.couponRepository = couponRepository;
        this.orderRepository = orderRepository;
    }

    // Add food to cart
    @Override
    public CartResponse addToCart(
            String email,
            AddToCartRequest request) {

        Cart cart = getOrCreateCart(email);

        Food food = getFood(request.getFoodId());

        validateFoodAvailability(food);

        CartItem cartItem = cartItemRepository
                .findByCartIdAndFoodId(cart.getId(), food.getId())
                .orElse(null);

        if (cartItem != null) {

            cartItem.setQuantity(
                    cartItem.getQuantity() + request.getQuantity());

            cartItem.setUnitPrice(food.getPrice());

        } else {

            cartItem = new CartItem();

            cartItem.setCart(cart);
            cartItem.setFood(food);
            cartItem.setQuantity(request.getQuantity());
            cartItem.setUnitPrice(food.getPrice());
        }

        cartItemRepository.save(cartItem);

        return mapToCartResponse(cart);
    }

    // Get customer's cart
    @Override
    @Transactional(readOnly = true)
    public CartResponse getMyCart(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found."));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElse(null);

        if (cart == null) {

            CartResponse response = new CartResponse();

            response.setUserId(user.getId());
            response.setItems(new ArrayList<>());
            response.setTotalItems(0);
            response.setSubtotal(BigDecimal.ZERO);
            response.setCouponCode(null);
            response.setDiscountAmount(BigDecimal.ZERO);
            response.setPayableAmount(BigDecimal.ZERO);

            return response;
        }

        return mapToCartResponse(cart);
    }

    // Update cart item quantity
    @Override
    public CartResponse updateCartItem(
            String email,
            Long cartItemId,
            UpdateCartItemRequest request) {

        Cart cart = getOrCreateCart(email);

        CartItem cartItem = findCartItem(cart.getId(), cartItemId);

        validateFoodAvailability(cartItem.getFood());

        cartItem.setQuantity(request.getQuantity());
        cartItem.setUnitPrice(cartItem.getFood().getPrice());

        cartItemRepository.save(cartItem);

        return mapToCartResponse(cart);
    }

    // Remove individual item
    @Override
    public CartResponse removeCartItem(
            String email,
            Long cartItemId) {

        Cart cart = getOrCreateCart(email);

        CartItem cartItem = findCartItem(cart.getId(), cartItemId);

        cartItemRepository.delete(cartItem);

        return mapToCartResponse(cart);
    }

    // Clear entire cart
    @Override
    public void clearCart(String email) {

        Cart cart = getOrCreateCart(email);

        cartItemRepository.deleteByCartId(cart.getId());

        cart.setAppliedCoupon(null);

        cartRepository.save(cart);
    }

    // Get or create customer cart
    private Cart getOrCreateCart(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found."));

        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {

                    Cart newCart = new Cart();

                    newCart.setUser(user);

                    return cartRepository.save(newCart);
                });
    }

    // Find food item
    private Food getFood(Long foodId) {

        return foodRepository.findById(foodId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Food item not found with ID: " + foodId));
    }

    // Validate food availability
    private void validateFoodAvailability(Food food) {

        if (!food.isAvailable()) {

            throw new IllegalArgumentException(
                    "This food item is currently unavailable.");
        }

        if (!food.getCategory().isActive()) {

            throw new IllegalArgumentException(
                    "This food category is currently unavailable.");
        }
    }

    // Find cart item belonging to customer's cart
    private CartItem findCartItem(Long cartId, Long cartItemId) {

        return cartItemRepository.findByCartId(cartId)
                .stream()
                .filter(item -> item.getId().equals(cartItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cart item not found."));
    }

    // Convert Cart entity to CartResponse
    private CartResponse mapToCartResponse(Cart cart) {

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getId());

        List<CartItemResponse> itemResponses = new ArrayList<>();

        BigDecimal subtotal = BigDecimal.ZERO;

        int totalItems = 0;

        // Calculate cart subtotal
        for (CartItem item : cartItems) {

            Food food = item.getFood();

            // Always use current menu price
            BigDecimal currentPrice = food.getPrice();

            BigDecimal itemTotal = currentPrice.multiply(
                    BigDecimal.valueOf(item.getQuantity()));

            subtotal = subtotal.add(itemTotal);

            totalItems += item.getQuantity();

            CartItemResponse itemResponse = new CartItemResponse();

            itemResponse.setCartItemId(item.getId());
            itemResponse.setFoodId(food.getId());
            itemResponse.setFoodName(food.getName());
            itemResponse.setImageUrl(food.getImageUrl());
            itemResponse.setUnitPrice(currentPrice);
            itemResponse.setQuantity(item.getQuantity());
            itemResponse.setItemTotal(itemTotal);
            itemResponse.setVegetarian(food.isVegetarian());

            itemResponse.setAvailable(
                    food.isAvailable() && food.getCategory().isActive());

            itemResponses.add(itemResponse);
        }

        // Create effectively final subtotal for lambda expressions
        final BigDecimal cartSubtotal = subtotal;

        // Default coupon values
        BigDecimal discountAmount = BigDecimal.ZERO;

        String couponCode = null;

        // Check manually applied coupon first
        Coupon coupon = cart.getAppliedCoupon();

        // If no manual coupon exists, check automatic first-order offer
        if (coupon == null && cartSubtotal.compareTo(BigDecimal.ZERO) > 0) {

            Long userId = cart.getUser().getId();

            boolean hasPreviousOrders =
                    orderRepository.existsByUserId(userId);

            if (!hasPreviousOrders) {

                List<Coupon> automaticCoupons =
                        couponRepository
                                .findByApplicationTypeAndEligibilityTypeAndActiveTrue(
                                        CouponApplicationType.AUTOMATIC,
                                        CouponEligibilityType.FIRST_ORDER);

                LocalDateTime now = LocalDateTime.now();

                coupon = automaticCoupons.stream()

                        .filter(c -> c.getStartDate() == null
                                || !now.isBefore(c.getStartDate()))

                        .filter(c -> c.getEndDate() == null
                                || !now.isAfter(c.getEndDate()))

                        .filter(c -> cartSubtotal.compareTo(
                                c.getMinimumOrderAmount()) >= 0)

                        .filter(c -> c.getOverallUsageLimit() == null
                                || c.getUsedCount() < c.getOverallUsageLimit())

                        .findFirst()
                        .orElse(null);
            }
        }

        // Calculate coupon discount
        if (coupon != null && cartSubtotal.compareTo(BigDecimal.ZERO) > 0) {

            if (coupon.isActive()) {

                if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {

                    discountAmount = cartSubtotal
                            .multiply(coupon.getDiscountValue())
                            .divide(
                                    BigDecimal.valueOf(100),
                                    2,
                                    RoundingMode.HALF_UP);

                    // Apply maximum discount limit
                    if (coupon.getMaximumDiscountAmount() != null
                            && discountAmount.compareTo(
                                    coupon.getMaximumDiscountAmount()) > 0) {

                        discountAmount =
                                coupon.getMaximumDiscountAmount();
                    }

                } else {

                    // Fixed amount discount
                    discountAmount = coupon.getDiscountValue();
                }

                // Discount cannot exceed subtotal
                if (discountAmount.compareTo(cartSubtotal) > 0) {

                    discountAmount = cartSubtotal;
                }

                // Automatic coupons have no coupon code
                couponCode = coupon.getCouponCode();
            }
        }

        // Calculate final payable amount
        BigDecimal payableAmount = subtotal.subtract(discountAmount);

        // Prepare cart response
        CartResponse response = new CartResponse();

        response.setCartId(cart.getId());
        response.setUserId(cart.getUser().getId());
        response.setItems(itemResponses);
        response.setTotalItems(totalItems);
        response.setSubtotal(subtotal);
        response.setCouponCode(couponCode);
        response.setDiscountAmount(discountAmount);
        response.setPayableAmount(payableAmount);
        response.setCreatedAt(cart.getCreatedAt());
        response.setUpdatedAt(cart.getUpdatedAt());

        return response;
    }
}