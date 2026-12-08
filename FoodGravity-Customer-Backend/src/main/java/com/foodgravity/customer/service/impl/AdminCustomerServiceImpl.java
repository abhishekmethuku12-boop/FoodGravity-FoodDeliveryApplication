package com.foodgravity.customer.service.impl;


import java.util.List;

import org.springframework.stereotype.Service;

import com.foodgravity.customer.dto.response.AdminCustomerResponse;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.AdminCustomerService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminCustomerServiceImpl implements AdminCustomerService {

    private final UserRepository userRepository;

    @Override
    public List<AdminCustomerResponse> getAllCustomers() {

        return userRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public AdminCustomerResponse getCustomerById(Long customerId) {

        User user = userRepository.findById(customerId)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found with ID: " + customerId));

        return mapToResponse(user);
    }

    @Override
    public List<AdminCustomerResponse> searchCustomers(String keyword) {

        return userRepository.findAll()
                .stream()
                .filter(user ->
                        (user.getFullName() != null &&
                         user.getFullName().toLowerCase().contains(keyword.toLowerCase()))
                        ||
                        (user.getEmail() != null &&
                         user.getEmail().toLowerCase().contains(keyword.toLowerCase())))
                .map(this::mapToResponse)
                .toList();
    }

    private AdminCustomerResponse mapToResponse(User user) {

        return new AdminCustomerResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getMobileNumber(),
                user.isEmailVerified(),
                user.getCreatedAt()
        );
    }
}