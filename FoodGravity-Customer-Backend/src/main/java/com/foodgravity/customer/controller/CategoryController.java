package com.foodgravity.customer.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.dto.response.CategoryResponse;
import com.foodgravity.customer.service.CategoryService;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Get all active categories
    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getActiveCategories() {

        List<CategoryResponse> categories =
                categoryService.getActiveCategories();

        ApiResponse<List<CategoryResponse>> response =
                new ApiResponse<>(
                        true,
                        "Categories retrieved successfully.",
                        categories,
                        LocalDateTime.now()
                );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}