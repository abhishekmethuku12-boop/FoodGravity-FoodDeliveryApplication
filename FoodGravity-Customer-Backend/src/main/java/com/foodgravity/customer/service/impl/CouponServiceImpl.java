package com.foodgravity.customer.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.CouponRequest;
import com.foodgravity.customer.dto.response.CartResponse;
import com.foodgravity.customer.dto.response.CouponResponse;
import com.foodgravity.customer.dto.response.CouponValidationResponse;
import com.foodgravity.customer.entity.Cart;
import com.foodgravity.customer.entity.Coupon;
import com.foodgravity.customer.entity.CouponApplicationType;
import com.foodgravity.customer.entity.CouponEligibilityType;
import com.foodgravity.customer.entity.DiscountType;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.CartRepository;
import com.foodgravity.customer.repository.CouponRepository;
import com.foodgravity.customer.repository.CouponUsageRepository;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.CartService;
import com.foodgravity.customer.service.CouponService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final UserRepository userRepository;
    private final CartService cartService;
    private final CartRepository cartRepository;
    // CREATE COUPON
    @Override
    public CouponResponse createCoupon(CouponRequest request) {

        validateCouponConfiguration(request);

        if (request.getApplicationType() == CouponApplicationType.CODE_BASED) {

            String couponCode = request.getCouponCode().trim().toUpperCase();

            if (couponRepository.existsByCouponCode(couponCode)) {
                throw new IllegalArgumentException("Coupon code already exists.");
            }
        }

        Coupon coupon = new Coupon();

        mapRequestToCoupon(request, coupon);

        Coupon savedCoupon = couponRepository.save(coupon);

        return mapToResponse(savedCoupon);
    }

    // UPDATE COUPON
    @Override
    public CouponResponse updateCoupon(Long couponId, CouponRequest request) {

        validateCouponConfiguration(request);

        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coupon not found with ID: " + couponId));

        if (request.getApplicationType() == CouponApplicationType.CODE_BASED) {

            String couponCode = request.getCouponCode().trim().toUpperCase();

            couponRepository.findByCouponCode(couponCode)
                    .ifPresent(existingCoupon -> {
                        if (!existingCoupon.getId().equals(couponId)) {
                            throw new IllegalArgumentException(
                                    "Coupon code already exists.");
                        }
                    });
        }

        mapRequestToCoupon(request, coupon);

        Coupon updatedCoupon = couponRepository.save(coupon);

        return mapToResponse(updatedCoupon);
    }

    // GET COUPON BY ID
    @Override
    @Transactional(readOnly = true)
    public CouponResponse getCouponById(Long couponId) {

        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coupon not found with ID: " + couponId));

        return mapToResponse(coupon);
    }

    // ACTIVATE / DEACTIVATE COUPON
    @Override
    public CouponResponse updateCouponStatus(Long couponId, boolean active) {

        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coupon not found with ID: " + couponId));

        coupon.setActive(active);

        Coupon updatedCoupon = couponRepository.save(coupon);

        return mapToResponse(updatedCoupon);
    }

    // VALIDATE COUPON
    @Override
    @Transactional(readOnly = true)
    public CouponValidationResponse validateCoupon(String email, String couponCode) {

        // Get customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found."));

        // Get actual cart subtotal from backend
        CartResponse cart = cartService.getMyCart(email);

        BigDecimal orderAmount = cart.getSubtotal();

        if (orderAmount == null || orderAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Your cart is empty.");
        }

        // Find coupon
        String normalizedCode = couponCode.trim().toUpperCase();

        Coupon coupon = couponRepository.findByCouponCode(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Invalid coupon code."));

        // Check active status
        if (!coupon.isActive()) {
            throw new IllegalArgumentException("This coupon is inactive.");
        }

        // Only manually entered coupons can be validated here
        if (coupon.getApplicationType() != CouponApplicationType.CODE_BASED) {
            throw new IllegalArgumentException(
                    "This coupon is not a code-based coupon.");
        }

        // Check validity period
        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(coupon.getStartDate())) {
            throw new IllegalArgumentException(
                    "This coupon is not valid yet.");
        }

        if (now.isAfter(coupon.getEndDate())) {
            throw new IllegalArgumentException(
                    "This coupon has expired.");
        }

        // Check minimum order amount
        if (orderAmount.compareTo(coupon.getMinimumOrderAmount()) < 0) {
            throw new IllegalArgumentException(
                    "Minimum order amount for this coupon is ₹"
                            + coupon.getMinimumOrderAmount());
        }

        // Check overall usage limit
        if (coupon.getOverallUsageLimit() != null) {

            long totalUsage = couponUsageRepository.countByCoupon_Id(coupon.getId());

            if (totalUsage >= coupon.getOverallUsageLimit()) {
                throw new IllegalArgumentException(
                        "This coupon usage limit has been reached.");
            }
        }

        // Check per-customer usage limit
        if (coupon.getPerCustomerUsageLimit() != null) {

            long customerUsage = couponUsageRepository
                    .countByCoupon_IdAndUser_Id(coupon.getId(), user.getId());

            if (customerUsage >= coupon.getPerCustomerUsageLimit()) {
                throw new IllegalArgumentException(
                        "You have already used this coupon the maximum allowed number of times.");
            }
        }

        // First-order eligibility will be checked after Order module implementation
        if (coupon.getEligibilityType() == CouponEligibilityType.FIRST_ORDER) {
            throw new IllegalStateException(
                    "First-order eligibility will be implemented with the Order module.");
        }

        // Calculate discount
        BigDecimal discountAmount;

        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {

            discountAmount = orderAmount
                    .multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            // Apply maximum discount cap
            if (coupon.getMaximumDiscountAmount() != null
                    && discountAmount.compareTo(
                            coupon.getMaximumDiscountAmount()) > 0) {

                discountAmount = coupon.getMaximumDiscountAmount();
            }

        } else {

            // Fixed amount discount
            discountAmount = coupon.getDiscountValue();
        }

        // Discount cannot exceed cart subtotal
        if (discountAmount.compareTo(orderAmount) > 0) {
            discountAmount = orderAmount;
        }

        // Calculate payable amount
        BigDecimal payableAmount = orderAmount.subtract(discountAmount);

        // Prepare response
        CouponValidationResponse response = new CouponValidationResponse();

        response.setCouponId(coupon.getId());
        response.setCouponCode(coupon.getCouponCode());
        response.setDiscountType(coupon.getDiscountType());
        response.setApplicationType(coupon.getApplicationType());
        response.setOrderAmount(orderAmount);
        response.setDiscountAmount(discountAmount);
        response.setPayableAmount(payableAmount);
        response.setMessage("Coupon applied successfully. You saved ₹"
                + discountAmount);

        return response;
    }

    // VALIDATE COUPON CONFIGURATION
    private void validateCouponConfiguration(CouponRequest request) {

        if (request.getApplicationType() == null
                || request.getDiscountType() == null
                || request.getEligibilityType() == null) {

            throw new IllegalArgumentException(
                    "Coupon application type, discount type and eligibility type are required.");
        }

        if (request.getApplicationType() == CouponApplicationType.CODE_BASED
                && (request.getCouponCode() == null
                        || request.getCouponCode().isBlank())) {

            throw new IllegalArgumentException(
                    "Coupon code is required for code-based coupons.");
        }

        if (request.getApplicationType() == CouponApplicationType.AUTOMATIC
                && request.getCouponCode() != null
                && !request.getCouponCode().isBlank()) {

            throw new IllegalArgumentException(
                    "Automatic coupons must not have a coupon code.");
        }

        if (request.getStartDate() == null || request.getEndDate() == null
                || !request.getEndDate().isAfter(request.getStartDate())) {

            throw new IllegalArgumentException(
                    "Coupon end date must be after its start date.");
        }

        if (request.getDiscountType() == DiscountType.PERCENTAGE
                && request.getDiscountValue().compareTo(BigDecimal.valueOf(100)) > 0) {

            throw new IllegalArgumentException(
                    "Percentage discount cannot exceed 100%.");
        }
    }

    // MAP REQUEST TO ENTITY
    private void mapRequestToCoupon(CouponRequest request, Coupon coupon) {

        coupon.setCouponCode(
                request.getCouponCode() == null
                        || request.getCouponCode().isBlank()
                                ? null
                                : request.getCouponCode().trim().toUpperCase());

        coupon.setDescription(request.getDescription());
        coupon.setDiscountType(request.getDiscountType());
        coupon.setApplicationType(request.getApplicationType());
        coupon.setEligibilityType(request.getEligibilityType());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setMinimumOrderAmount(request.getMinimumOrderAmount());
        coupon.setMaximumDiscountAmount(request.getMaximumDiscountAmount());
        coupon.setStartDate(request.getStartDate());
        coupon.setEndDate(request.getEndDate());
        coupon.setOverallUsageLimit(request.getOverallUsageLimit());
        coupon.setPerCustomerUsageLimit(request.getPerCustomerUsageLimit());
        coupon.setActive(request.isActive());
    }
    @Override
    public CartResponse applyCoupon(String email, String couponCode) {

        // Validate coupon and calculate discount
        validateCoupon(email, couponCode);

        // Find customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found."));

        // Find customer's cart
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shopping cart not found."));

        // Find coupon
        Coupon coupon = couponRepository.findByCouponCode(
                couponCode.trim().toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coupon not found."));

        // Apply coupon
        cart.setAppliedCoupon(coupon);

        cartRepository.save(cart);

        // Return updated cart
        return cartService.getMyCart(email);
    }
    // MAP ENTITY TO RESPONSE
    private CouponResponse mapToResponse(Coupon coupon) {

        CouponResponse response = new CouponResponse();

        response.setCouponId(coupon.getId());
        response.setCouponCode(coupon.getCouponCode());
        response.setDescription(coupon.getDescription());
        response.setDiscountType(coupon.getDiscountType());
        response.setApplicationType(coupon.getApplicationType());
        response.setEligibilityType(coupon.getEligibilityType());
        response.setDiscountValue(coupon.getDiscountValue());
        response.setMinimumOrderAmount(coupon.getMinimumOrderAmount());
        response.setMaximumDiscountAmount(coupon.getMaximumDiscountAmount());
        response.setStartDate(coupon.getStartDate());
        response.setEndDate(coupon.getEndDate());
        response.setOverallUsageLimit(coupon.getOverallUsageLimit());
        response.setPerCustomerUsageLimit(coupon.getPerCustomerUsageLimit());
        response.setUsedCount(coupon.getUsedCount());
        response.setActive(coupon.isActive());
        response.setCreatedAt(coupon.getCreatedAt());
        response.setUpdatedAt(coupon.getUpdatedAt());

        return response;
    }
    @Override
    public CartResponse removeCoupon(String email) {

        // Find customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found."));

        // Find customer's cart
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shopping cart not found."));

        // Remove applied coupon
        cart.setAppliedCoupon(null);

        cartRepository.save(cart);

        // Return updated cart
        return cartService.getMyCart(email);
    }
}