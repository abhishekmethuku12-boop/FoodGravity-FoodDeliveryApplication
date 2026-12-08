package com.foodgravity.customer.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.foodgravity.customer.entity.OrderItem;
import com.foodgravity.customer.entity.OrderStatus;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Find all items belonging to an order
    List<OrderItem> findByOrderId(Long orderId);

    // Count items in an order
    long countByOrderId(Long orderId);

    // Check whether a customer purchased a particular food
    // and received it in a delivered order
    @Query("""
            SELECT CASE WHEN COUNT(oi) > 0 THEN true ELSE false END
            FROM OrderItem oi
            WHERE oi.food.id = :foodId
            AND oi.order.user.id = :userId
            AND oi.order.orderStatus = :status
            """)
    boolean existsDeliveredPurchaseByFoodAndCustomer(
            @Param("foodId") Long foodId,
            @Param("userId") Long userId,
            @Param("status") OrderStatus status
    );
}