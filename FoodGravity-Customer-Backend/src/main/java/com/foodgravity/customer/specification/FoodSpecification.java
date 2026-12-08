package com.foodgravity.customer.specification;

import java.math.BigDecimal;

import org.springframework.data.jpa.domain.Specification;

import com.foodgravity.customer.entity.Food;

import jakarta.persistence.criteria.Predicate;

public class FoodSpecification {

    public static Specification<Food> filterFoods(
            String keyword,
            Long categoryId,
            Boolean vegetarian,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean available) {

        return (root, query, criteriaBuilder) -> {

            Predicate predicate = criteriaBuilder.conjunction();

            // Search by food name or description
            if (keyword != null && !keyword.isBlank()) {

                String searchKeyword =
                        "%" + keyword.toLowerCase().trim() + "%";

                Predicate namePredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        searchKeyword
                );

                Predicate descriptionPredicate = criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("description")),
                        searchKeyword
                );

                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.or(
                                namePredicate,
                                descriptionPredicate
                        )
                );
            }

            // Filter by category
            if (categoryId != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(
                                root.get("category").get("id"),
                                categoryId
                        )
                );
            }

            // Filter vegetarian or non-vegetarian
            if (vegetarian != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(
                                root.get("vegetarian"),
                                vegetarian
                        )
                );
            }

            // Minimum price
            if (minPrice != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("price"),
                                minPrice
                        )
                );
            }

            // Maximum price
            if (maxPrice != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.lessThanOrEqualTo(
                                root.get("price"),
                                maxPrice
                        )
                );
            }

            // Filter by availability
            if (available != null) {
                predicate = criteriaBuilder.and(
                        predicate,
                        criteriaBuilder.equal(
                                root.get("available"),
                                available
                        )
                );
            }

            return predicate;
        };
    }
}