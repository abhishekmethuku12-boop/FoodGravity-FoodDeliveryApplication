package com.foodgravity.customer.entity;

public enum SupportIssue {

    // ORDER ISSUES
    ORDER_NOT_RECEIVED(
            SupportCategory.ORDER,
            "Where is my order?",
            "Check your order history to see the latest order status. If the order is delayed, contact support."
    ),

    WRONG_ITEM(
            SupportCategory.ORDER,
            "Wrong item received",
            "Please check your order details. If you received an incorrect item, contact support."
    ),

    MISSING_ITEM(
            SupportCategory.ORDER,
            "Missing item",
            "Compare your delivered items with your order details. Contact support if an item is missing."
    ),

    LATE_DELIVERY(
            SupportCategory.ORDER,
            "Order delivered late",
            "Check your order timeline. Contact support if the delivery delay caused a problem."
    ),

    // PAYMENT ISSUES
    PAYMENT_DEDUCTED(
            SupportCategory.PAYMENT,
            "Payment deducted but order not confirmed",
            "Check your order history and payment status. If the amount was deducted but the order is not confirmed, contact support."
    ),

    PAYMENT_FAILED(
            SupportCategory.PAYMENT,
            "Payment failed",
            "Check your payment status. If money was deducted, contact support before attempting another payment."
    ),

    DOUBLE_PAYMENT(
            SupportCategory.PAYMENT,
            "Double payment",
            "Check your payment history for duplicate transactions. Contact support if you were charged twice."
    ),

    // CANCELLATION AND REFUND
    CANCEL_ORDER(
            SupportCategory.CANCELLATION_REFUND,
            "Cancel my order",
            "Open your order details and check whether cancellation is available. If you cannot cancel, contact support."
    ),

    REFUND_NOT_RECEIVED(
            SupportCategory.CANCELLATION_REFUND,
            "Refund not received",
            "Check your payment and refund status. Refund processing time may vary. Contact support if the refund is delayed."
    ),

    REFUND_STATUS(
            SupportCategory.CANCELLATION_REFUND,
            "Check refund status",
            "Open your order details and check the refund status. Contact support if you need further assistance."
    ),

    // FOOD QUALITY
    FOOD_QUALITY(
            SupportCategory.FOOD_QUALITY,
            "Food quality issue",
            "Please describe the food quality problem and contact support for assistance."
    ),

    DAMAGED_PACKAGING(
            SupportCategory.FOOD_QUALITY,
            "Damaged packaging",
            "Keep the delivered packaging and describe the damage. Contact support for assistance."
    ),

    INCORRECT_FOOD(
            SupportCategory.FOOD_QUALITY,
            "Incorrect food received",
            "Compare the delivered food with your order details and contact support."
    ),

    // ACCOUNT ISSUES
    LOGIN_ISSUE(
            SupportCategory.ACCOUNT,
            "Unable to log in",
            "Check your email and password. If you forgot your password, use the Forgot Password option."
    ),

    PROFILE_ISSUE(
            SupportCategory.ACCOUNT,
            "Unable to update profile",
            "Check the information you entered and try again. Contact support if the problem continues."
    ),

    // OTHER
    OTHER_ISSUE(
            SupportCategory.OTHER,
            "Other issue",
            "Please describe your problem in detail and contact support."
    );

    private final SupportCategory category;
    private final String displayName;
    private final String suggestedSolution;

    SupportIssue(
            SupportCategory category,
            String displayName,
            String suggestedSolution) {

        this.category = category;
        this.displayName = displayName;
        this.suggestedSolution = suggestedSolution;
    }

    public SupportCategory getCategory() {
        return category;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSuggestedSolution() {
        return suggestedSolution;
    }
}