package com.foodgravity.customer.service;

import java.util.List;

import com.foodgravity.customer.dto.request.AddressRequest;
import com.foodgravity.customer.dto.response.AddressResponse;

public interface AddressService {

    // Add a new address
    AddressResponse addAddress(String email, AddressRequest request);

    // Get all addresses of the logged-in customer
    List<AddressResponse> getAllAddresses(String email);

    // Get a particular address
    AddressResponse getAddressById(String email, Long addressId);

    // Update an existing address
    AddressResponse updateAddress(
            String email, Long addressId, AddressRequest request);

    // Delete an address
    void deleteAddress(String email, Long addressId);

    // Set an address as default
    AddressResponse setDefaultAddress(String email, Long addressId);
}