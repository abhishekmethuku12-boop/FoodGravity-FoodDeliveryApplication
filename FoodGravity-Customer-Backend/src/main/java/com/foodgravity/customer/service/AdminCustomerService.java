package com.foodgravity.customer.service;

import java.util.List;

import com.foodgravity.customer.dto.response.AdminCustomerResponse;

public interface AdminCustomerService {

    List<AdminCustomerResponse> getAllCustomers();

    AdminCustomerResponse getCustomerById(Long customerId);

    List<AdminCustomerResponse> searchCustomers(String keyword);
}