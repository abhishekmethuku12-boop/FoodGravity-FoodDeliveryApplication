package com.foodgravity.customer.entity;

public enum SupportCategory {

    ORDER("Order Issues"),
    PAYMENT("Payment Issues"),
    CANCELLATION_REFUND("Cancellation & Refund"),
    FOOD_QUALITY("Food Quality"),
    ACCOUNT("Account Issues"),
    OTHER("Other Issues");

    private final String displayName;

    SupportCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}