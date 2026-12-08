package com.foodgravity.customer.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.CategoryRequest;
import com.foodgravity.customer.dto.response.CategoryResponse;
import com.foodgravity.customer.entity.Category;
import com.foodgravity.customer.exception.DuplicateResourceException;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.CategoryRepository;
import com.foodgravity.customer.service.CategoryService;

@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // Create a new category
    @Override
    public CategoryResponse createCategory(CategoryRequest request) {

        String name = request.getName().trim();

        if (categoryRepository.existsByName(name)) {
            throw new DuplicateResourceException(
                    "Category already exists.");
        }

        Category category = new Category();

        updateCategoryFields(category, request);

        Category savedCategory = categoryRepository.save(category);

        return mapToResponse(savedCategory);
    }

    // Get all categories
    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get only active categories
    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {

        return categoryRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get category by ID
    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found."));

        return mapToResponse(category);
    }

    // Update category
    @Override
    public CategoryResponse updateCategory(
            Long categoryId, CategoryRequest request) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found."));

        String name = request.getName().trim();

        categoryRepository.findByName(name)
                .filter(existingCategory ->
                        !existingCategory.getId().equals(categoryId))
                .ifPresent(existingCategory -> {
                    throw new DuplicateResourceException(
                            "Category name already exists.");
                });

        updateCategoryFields(category, request);

        Category updatedCategory = categoryRepository.save(category);

        return mapToResponse(updatedCategory);
    }

    // Soft delete category
    @Override
    public void deleteCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found."));

        category.setActive(false);

        categoryRepository.save(category);
    }

    // Update category fields
    private void updateCategoryFields(
            Category category, CategoryRequest request) {

        category.setName(request.getName().trim());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());
    }

    // Convert Category entity into CategoryResponse DTO
    private CategoryResponse mapToResponse(Category category) {

        CategoryResponse response = new CategoryResponse();

        response.setCategoryId(category.getId());
        response.setName(category.getName());
        response.setDescription(category.getDescription());
        response.setImageUrl(category.getImageUrl());
        response.setActive(category.isActive());
        response.setCreatedAt(category.getCreatedAt());
        response.setUpdatedAt(category.getUpdatedAt());

        return response;
    }
}