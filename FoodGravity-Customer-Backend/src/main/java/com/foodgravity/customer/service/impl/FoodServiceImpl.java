package com.foodgravity.customer.service.impl;

import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.FoodRequest;
import com.foodgravity.customer.dto.response.FoodResponse;
import com.foodgravity.customer.entity.Category;
import com.foodgravity.customer.entity.Food;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.CategoryRepository;
import com.foodgravity.customer.repository.FoodRepository;
import com.foodgravity.customer.service.FoodService;
import com.foodgravity.customer.specification.FoodSpecification;

@Service
@Transactional
public class FoodServiceImpl implements FoodService {

    private final FoodRepository foodRepository;
    private final CategoryRepository categoryRepository;

    public FoodServiceImpl(
            FoodRepository foodRepository,
            CategoryRepository categoryRepository) {

        this.foodRepository = foodRepository;
        this.categoryRepository = categoryRepository;
    }

    // Create food
    @Override
    public FoodResponse createFood(FoodRequest request) {

        Category category = getCategory(request.getCategoryId());

        Food food = new Food();

        updateFoodFields(food, request, category);

        food.setAvailable(true);

        Food savedFood = foodRepository.save(food);

        return mapToResponse(savedFood);
    }

    // Update food
    @Override
    public FoodResponse updateFood(Long foodId, FoodRequest request) {

        Food food = getFood(foodId);

        Category category = getCategory(request.getCategoryId());

        updateFoodFields(food, request, category);

        Food updatedFood = foodRepository.save(food);

        return mapToResponse(updatedFood);
    }

    // Soft delete food
    @Override
    public void deleteFood(Long foodId) {

        Food food = getFood(foodId);

        food.setAvailable(false);

        foodRepository.save(food);
    }

    // Get all available food items
    @Override
    @Transactional(readOnly = true)
    public List<FoodResponse> getAllAvailableFoods() {

        return foodRepository.findByAvailableTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get food by ID
    @Override
    @Transactional(readOnly = true)
    public FoodResponse getFoodById(Long foodId) {

        Food food = getFood(foodId);

        if (!food.isAvailable()) {
            throw new ResourceNotFoundException(
                    "Food item is currently unavailable.");
        }

        return mapToResponse(food);
    }

    // Get available food items by category
    @Override
    @Transactional(readOnly = true)
    public List<FoodResponse> getFoodsByCategory(Long categoryId) {

        getCategory(categoryId);

        return foodRepository
                .findByCategoryIdAndAvailableTrue(categoryId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Find category
    private Category getCategory(Long categoryId) {

        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with ID: " + categoryId));
    }

    // Find food
    private Food getFood(Long foodId) {

        return foodRepository.findById(foodId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Food item not found with ID: " + foodId));
    }

    // Update food fields
    private void updateFoodFields(
            Food food,
            FoodRequest request,
            Category category) {

        food.setName(request.getName().trim());
        food.setDescription(request.getDescription());
        food.setPrice(request.getPrice());
        food.setImageUrl(request.getImageUrl());
        food.setVegetarian(request.isVegetarian());
        food.setPreparationTime(request.getPreparationTime());
        food.setCategory(category);
    }

    // Convert Entity to Response DTO
    private FoodResponse mapToResponse(Food food) {

        FoodResponse response = new FoodResponse();

        response.setFoodId(food.getId());
        response.setName(food.getName());
        response.setDescription(food.getDescription());
        response.setPrice(food.getPrice());
        response.setImageUrl(food.getImageUrl());
        response.setVegetarian(food.isVegetarian());
        response.setAvailable(food.isAvailable());
        response.setPreparationTime(food.getPreparationTime());

        response.setCategoryId(food.getCategory().getId());
        response.setCategoryName(food.getCategory().getName());

        response.setCreatedAt(food.getCreatedAt());
        response.setUpdatedAt(food.getUpdatedAt());
        response.setAverageRating(food.getAverageRating());
        response.setTotalReviews(food.getTotalReviews());
        return response;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<FoodResponse> searchFoods(
            String keyword,
            Long categoryId,
            Boolean vegetarian,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean available,
            String sortBy,
            String direction,
            int page,
            int size) {

        // Validate page and size
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative.");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100.");
        }

        // Validate price range
        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be greater than maximum price.");
        }

        // Default sorting
        if (sortBy == null || sortBy.isBlank()) {
            sortBy = "name";
        }

        List<String> allowedSortFields = List.of(
                "name",
                "price",
                "averageRating",
                "totalReviews",
                "createdAt"
        );

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sorting field: " + sortBy);
        }

        // Default direction
        if (direction == null || direction.isBlank()) {
            direction = "asc";
        }

        Sort sort;

        if ("asc".equalsIgnoreCase(direction)) {
            sort = Sort.by(Sort.Direction.ASC, sortBy);
        } else if ("desc".equalsIgnoreCase(direction)) {
            sort = Sort.by(Sort.Direction.DESC, sortBy);
        } else {
            throw new IllegalArgumentException(
                    "Invalid sorting direction. Use asc or desc.");
        }

        // Create pageable object
        Pageable pageable = PageRequest.of(page, size, sort);

        // Build search specification
        var specification = FoodSpecification.filterFoods(
                keyword,
                categoryId,
                vegetarian,
                minPrice,
                maxPrice,
                available
        );

        // Fetch paginated results
        Page<Food> foodPage = foodRepository.findAll(
                specification,
                pageable
        );

        // Convert Food entities into FoodResponse
        return foodPage.map(this::mapToResponse);
    }
}