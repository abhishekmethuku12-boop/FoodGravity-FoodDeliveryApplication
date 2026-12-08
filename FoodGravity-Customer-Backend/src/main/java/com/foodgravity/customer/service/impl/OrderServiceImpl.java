package com.foodgravity.customer.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.PlaceOrderRequest;
import com.foodgravity.customer.dto.response.OrderItemResponse;
import com.foodgravity.customer.dto.response.OrderResponse;
import com.foodgravity.customer.entity.*;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.*;
import com.foodgravity.customer.service.CouponService;
import com.foodgravity.customer.service.OrderService;
import com.foodgravity.customer.service.PaymentService;
import com.foodgravity.customer.service.DeliveryDistanceService;
import com.foodgravity.customer.service.DeliveryChargeService;
import com.foodgravity.customer.notification.NotificationService;
import com.foodgravity.customer.util.OrderNumberGenerator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CouponUsageRepository couponUsageRepository;
    private final CouponRepository couponRepository;
    private final CouponService couponService;
    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;

    // Delivery services
    private final DeliveryDistanceService deliveryDistanceService;
    private final DeliveryChargeService deliveryChargeService;

    // Notification service
    private final NotificationService notificationService;

    // 1. Place a new order
    @Override
    @Transactional
    public OrderResponse placeOrder(
            String email,
            PlaceOrderRequest request) {

        // Find customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found."));

        // Verify delivery address belongs to customer
        Address address = addressRepository
                .findByIdAndUserId(request.getAddressId(), user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Delivery address not found."));

        // Find customer's cart
        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found."));

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getId());

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot place an order with an empty cart.");
        }

        // Calculate subtotal using current food prices
        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Food food = cartItem.getFood();

            if (!food.isAvailable()) {
                throw new IllegalArgumentException(
                        food.getName() + " is currently unavailable.");
            }

            if (!food.getCategory().isActive()) {
                throw new IllegalArgumentException(
                        food.getName() + " category is currently unavailable.");
            }

            BigDecimal itemTotal = food.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            subtotal = subtotal.add(itemTotal);
        }

        // Process coupon
        Coupon coupon = null;

        BigDecimal discountAmount = BigDecimal.ZERO;

        // Check manually applied coupon first
        if (cart.getAppliedCoupon() != null) {

            coupon = couponRepository
                    .findByIdForUpdate(cart.getAppliedCoupon().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Coupon not found."));

            if (coupon.getApplicationType()
                    != CouponApplicationType.CODE_BASED) {

                throw new IllegalStateException(
                        "Only code-based coupons can be applied manually.");
            }

            var validation = couponService.validateCoupon(
                    email,
                    coupon.getCouponCode());

            discountAmount = validation.getDiscountAmount();

        } else {

            // No manual coupon: check automatic first-order offer
            coupon = findAutomaticFirstOrderCoupon(user, subtotal);

            if (coupon != null) {

                // Calculate automatic discount
                discountAmount = calculateCouponDiscount(
                        coupon,
                        subtotal);
            }
        }

        // Calculate delivery fee using customer's saved location
        if (address.getLatitude() == null
                || address.getLongitude() == null) {

            throw new IllegalArgumentException(
                    "Please update your delivery address with a map location before placing an order.");
        }

        double distanceInKm = deliveryDistanceService.calculateDistanceInKm(
                address.getLatitude(),
                address.getLongitude());

        BigDecimal deliveryFee =
                deliveryChargeService.calculateDeliveryFee(distanceInKm);

        // Tax calculation (currently disabled)
        BigDecimal taxAmount = BigDecimal.ZERO;

        // Calculate final payable amount
        BigDecimal totalAmount = subtotal
                .subtract(discountAmount)
                .add(deliveryFee)
                .add(taxAmount);

        // Create order
        Order order = new Order();

        order.setOrderNumber(OrderNumberGenerator.generateOrderNumber());
        order.setUser(user);

        // Save delivery address snapshot
        order.setRecipientName(address.getRecipientName());
        order.setMobileNumber(address.getMobileNumber());
        order.setAddressLine1(address.getAddressLine1());
        order.setAddressLine2(address.getAddressLine2());
        order.setLandmark(address.getLandmark());
        order.setCity(address.getCity());
        order.setState(address.getState());
        order.setPincode(address.getPincode());
        order.setCountry(address.getCountry());

        // Save price details
        order.setSubtotal(subtotal);
        order.setDiscountAmount(discountAmount);
        order.setDeliveryFee(deliveryFee);
        order.setTaxAmount(taxAmount);
        order.setTotalAmount(totalAmount);

        // Save applied coupon reference
        order.setCoupon(coupon);

        order.setPaymentMethod(request.getPaymentMethod());
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setOrderStatus(OrderStatus.PLACED);

        order.setSpecialInstructions(request.getSpecialInstructions());

        order = orderRepository.save(order);

        // Create initial payment record
        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setPaymentMethod(order.getPaymentMethod());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setAmount(order.getTotalAmount());

        paymentRepository.save(payment);

        // Save individual order items
        for (CartItem cartItem : cartItems) {

            Food food = cartItem.getFood();

            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setFood(food);
            orderItem.setFoodName(food.getName());
            orderItem.setImageUrl(food.getImageUrl());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(food.getPrice());

            orderItem.setItemTotal(
                    food.getPrice().multiply(
                            BigDecimal.valueOf(cartItem.getQuantity())));

            orderItemRepository.save(orderItem);
        }

        // Record coupon usage
        if (coupon != null && discountAmount.compareTo(BigDecimal.ZERO) > 0) {

            CouponUsage usage = new CouponUsage();

            usage.setCoupon(coupon);
            usage.setUser(user);
            usage.setOrderId(order.getId());
            usage.setDiscountAmount(discountAmount);

            couponUsageRepository.save(usage);

            // Increment coupon usage count
            coupon.setUsedCount(
                    (coupon.getUsedCount() == null
                            ? 0
                            : coupon.getUsedCount()) + 1);

            couponRepository.save(coupon);
        }

        // Clear cart after successful order creation
        cartItemRepository.deleteByCartId(cart.getId());

        cart.setAppliedCoupon(null);

        cartRepository.save(cart);

        // Create order placement notification
        notificationService.createNotification(
                user.getId(),
                order.getId(),
                "Order Placed Successfully!",
                "Your order " + order.getOrderNumber()
                        + " has been placed successfully.",
                "ORDER"
        );

        return mapToOrderResponse(order);
    }

    // Find eligible automatic first-order coupon
    private Coupon findAutomaticFirstOrderCoupon(
            User user,
            BigDecimal subtotal) {

        // Check whether customer has placed any previous order
        boolean hasPreviousOrders =
                orderRepository.existsByUserId(user.getId());

        if (hasPreviousOrders) {
            return null;
        }

        // Find active automatic first-order coupons
        List<Coupon> automaticCoupons =
                couponRepository
                        .findByApplicationTypeAndEligibilityTypeAndActiveTrue(
                                CouponApplicationType.AUTOMATIC,
                                CouponEligibilityType.FIRST_ORDER);

        LocalDateTime now = LocalDateTime.now();

        for (Coupon availableCoupon : automaticCoupons) {

            // Lock coupon before processing usage
            Coupon coupon = couponRepository
                    .findByIdForUpdate(availableCoupon.getId())
                    .orElse(null);

            if (coupon == null || !coupon.isActive()) {
                continue;
            }

            // Check coupon validity dates
            if (coupon.getStartDate() != null
                    && now.isBefore(coupon.getStartDate())) {
                continue;
            }

            if (coupon.getEndDate() != null
                    && now.isAfter(coupon.getEndDate())) {
                continue;
            }

            // Check minimum order amount
            if (coupon.getMinimumOrderAmount() != null
                    && subtotal.compareTo(
                            coupon.getMinimumOrderAmount()) < 0) {
                continue;
            }

            // Check overall usage limit
            if (coupon.getOverallUsageLimit() != null
                    && coupon.getUsedCount() >= coupon.getOverallUsageLimit()) {
                continue;
            }

            return coupon;
        }

        return null;
    }

    // Calculate coupon discount
    private BigDecimal calculateCouponDiscount(
            Coupon coupon,
            BigDecimal subtotal) {

        BigDecimal discountAmount;

        if (coupon.getDiscountType() == DiscountType.PERCENTAGE) {

            discountAmount = subtotal
                    .multiply(coupon.getDiscountValue())
                    .divide(
                            BigDecimal.valueOf(100),
                            2,
                            RoundingMode.HALF_UP);

            // Apply maximum discount limit
            if (coupon.getMaximumDiscountAmount() != null
                    && discountAmount.compareTo(
                            coupon.getMaximumDiscountAmount()) > 0) {

                discountAmount = coupon.getMaximumDiscountAmount();
            }

        } else {

            // Fixed amount discount
            discountAmount = coupon.getDiscountValue();
        }

        // Discount cannot exceed subtotal
        if (discountAmount.compareTo(subtotal) > 0) {
            discountAmount = subtotal;
        }

        return discountAmount;
    }

    // 2. Get customer's order history
    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found."));

        return orderRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    // 3. Get a particular order
    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(
            String email,
            Long orderId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found."));

        Order order = orderRepository
                .findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found."));

        return mapToOrderResponse(order);
    }

    // 4. Cancel an order and process refund if required
    @Override
    @Transactional
    public OrderResponse cancelOrder(
            String email,
            Long orderId) {

        // Find customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found."));

        // Lock order to prevent simultaneous payment/cancellation operations
        Order order = orderRepository
                .findByIdAndUserIdForUpdate(orderId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found."));

        // Check cancellation eligibility
        if (order.getOrderStatus() != OrderStatus.PLACED
                && order.getOrderStatus() != OrderStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "This order cannot be cancelled at its current status.");
        }

        // Cancel order
        order.setOrderStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);

        // Automatically refund successful online payments
        if (order.getPaymentStatus() == PaymentStatus.SUCCESS) {

            paymentService.refundPayment(
                    order.getId(),
                    "Customer cancelled the order.");
        }

        // Create order cancellation notification
        notificationService.createNotification(
                user.getId(),
                order.getId(),
                "Order Cancelled",
                "Your order " + order.getOrderNumber()
                        + " has been cancelled successfully.",
                "ORDER"
        );

        return mapToOrderResponse(order);
    }

    // 5. Convert Order entity into OrderResponse DTO
    private OrderResponse mapToOrderResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setOrderId(order.getId());
        response.setOrderNumber(order.getOrderNumber());

        response.setOrderStatus(order.getOrderStatus());
        response.setPaymentMethod(order.getPaymentMethod());
        response.setPaymentStatus(order.getPaymentStatus());

        // Delivery details
        response.setRecipientName(order.getRecipientName());
        response.setMobileNumber(order.getMobileNumber());
        response.setAddressLine1(order.getAddressLine1());
        response.setAddressLine2(order.getAddressLine2());
        response.setLandmark(order.getLandmark());
        response.setCity(order.getCity());
        response.setState(order.getState());
        response.setPincode(order.getPincode());
        response.setCountry(order.getCountry());

        // Price details
        response.setSubtotal(order.getSubtotal());
        response.setDiscountAmount(order.getDiscountAmount());
        response.setDeliveryFee(order.getDeliveryFee());
        response.setTaxAmount(order.getTaxAmount());
        response.setTotalAmount(order.getTotalAmount());

        if (order.getCoupon() != null) {
            response.setCouponCode(order.getCoupon().getCouponCode());
        }

        // Order items
        List<OrderItemResponse> items = orderItemRepository
                .findByOrderId(order.getId())
                .stream()
                .map(item -> {

                    OrderItemResponse itemResponse =
                            new OrderItemResponse();

                    itemResponse.setOrderItemId(item.getId());

                    if (item.getFood() != null) {
                        itemResponse.setFoodId(item.getFood().getId());
                    }

                    itemResponse.setFoodName(item.getFoodName());
                    itemResponse.setImageUrl(item.getImageUrl());
                    itemResponse.setQuantity(item.getQuantity());
                    itemResponse.setUnitPrice(item.getUnitPrice());
                    itemResponse.setItemTotal(item.getItemTotal());

                    return itemResponse;
                })
                .toList();

        response.setItems(items);

        response.setSpecialInstructions(order.getSpecialInstructions());
        response.setCreatedAt(order.getCreatedAt());
        response.setUpdatedAt(order.getUpdatedAt());

        return response;
    }
    
 // 5. Admin updates order status
    @Override
    @Transactional
    public OrderResponse updateOrderStatusByAdmin(
            Long orderId,
            OrderStatus newStatus) {

        // Find and lock the order
    	Order order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found."));

        OrderStatus currentStatus = order.getOrderStatus();

        // Validate status transition
        boolean validTransition = switch (currentStatus) {

            case PLACED ->
                    newStatus == OrderStatus.CONFIRMED
                    || newStatus == OrderStatus.CANCELLED;

            case CONFIRMED ->
                    newStatus == OrderStatus.PREPARING
                    || newStatus == OrderStatus.CANCELLED;

            case PREPARING ->
                    newStatus == OrderStatus.READY_FOR_PICKUP;

            case READY_FOR_PICKUP ->
                    newStatus == OrderStatus.OUT_FOR_DELIVERY
                    || newStatus == OrderStatus.DELIVERED;

            case OUT_FOR_DELIVERY ->
                    newStatus == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new IllegalStateException(
                    "Cannot change order status from "
                    + currentStatus + " to " + newStatus + ".");
        }

        // Update order status
        order.setOrderStatus(newStatus);

        orderRepository.save(order);

        // Process refund if admin cancels a successfully paid order
        if (newStatus == OrderStatus.CANCELLED
                && order.getPaymentStatus() == PaymentStatus.SUCCESS) {

            paymentService.refundPayment(
                    order.getId(),
                    "Order cancelled by restaurant admin.");
        }

        // Prepare notification
        String title;
        String message;

        switch (newStatus) {

            case CONFIRMED -> {
                title = "Order Confirmed!";
                message = "Your order " + order.getOrderNumber()
                        + " has been confirmed by the restaurant.";
            }

            case PREPARING -> {
                title = "Food Preparation Started";
                message = "Your order " + order.getOrderNumber()
                        + " is being prepared.";
            }

            case READY_FOR_PICKUP -> {
                title = "Order Ready!";
                message = "Your order " + order.getOrderNumber()
                        + " is ready for pickup.";
            }

            case OUT_FOR_DELIVERY -> {
                title = "Out for Delivery!";
                message = "Your order " + order.getOrderNumber()
                        + " is on its way.";
            }

            case DELIVERED -> {
                title = "Order Delivered!";
                message = "Your order " + order.getOrderNumber()
                        + " has been delivered successfully.";
            }

            case CANCELLED -> {
                title = "Order Cancelled";
                message = "Your order " + order.getOrderNumber()
                        + " has been cancelled by the restaurant.";
            }

            default -> throw new IllegalStateException(
                    "Unsupported order status.");
        }

        // Create customer notification
        notificationService.createNotification(
                order.getUser().getId(),
                order.getId(),
                title,
                message,
                "ORDER"
        );

        return mapToOrderResponse(order);
    }
}