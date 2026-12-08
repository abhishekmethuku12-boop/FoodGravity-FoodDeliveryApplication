package com.foodgravity.customer.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.AddressRequest;
import com.foodgravity.customer.dto.response.AddressResponse;
import com.foodgravity.customer.entity.Address;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.AddressRepository;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.AddressService;

@Service
@Transactional
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressServiceImpl(
            AddressRepository addressRepository,
            UserRepository userRepository) {

        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    // Find customer using authenticated email
    private User getUser(String email) {

        return userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found."));
    }

    // Add a new address
    @Override
    public AddressResponse addAddress(String email, AddressRequest request) {

        User user = getUser(email);

        Address address = new Address();

        boolean isFirstAddress =
                !addressRepository.existsByUserId(user.getId());

        if (request.isDefaultAddress() || isFirstAddress) {

            makeExistingAddressNonDefault(user.getId());

            address.setDefaultAddress(true);
        }

        address.setUser(user);

        updateAddressFields(address, request);

        Address savedAddress = addressRepository.save(address);

        return mapToResponse(savedAddress);
    }

    // Get all addresses
    @Override
    @Transactional(readOnly = true)
    public List<AddressResponse> getAllAddresses(String email) {

        User user = getUser(email);

        return addressRepository
                .findByUserIdOrderByDefaultAddressDescCreatedAtDesc(
                        user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get one address
    @Override
    @Transactional(readOnly = true)
    public AddressResponse getAddressById(String email, Long addressId) {

        User user = getUser(email);

        Address address = addressRepository
                .findByIdAndUserId(addressId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address not found."));

        return mapToResponse(address);
    }

    // Update an address
    @Override
    public AddressResponse updateAddress(
            String email, Long addressId, AddressRequest request) {

        User user = getUser(email);

        Address address = addressRepository
                .findByIdAndUserId(addressId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address not found."));

        if (request.isDefaultAddress()) {

            makeExistingAddressNonDefault(user.getId());

            address.setDefaultAddress(true);
        }

        updateAddressFields(address, request);

        Address updatedAddress = addressRepository.save(address);

        return mapToResponse(updatedAddress);
    }

    // Delete an address
    @Override
    public void deleteAddress(String email, Long addressId) {

        User user = getUser(email);

        Address address = addressRepository
                .findByIdAndUserId(addressId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address not found."));

        boolean wasDefault = address.isDefaultAddress();

        addressRepository.delete(address);

        if (wasDefault) {

            List<Address> remainingAddresses =
                    addressRepository
                    .findByUserIdOrderByDefaultAddressDescCreatedAtDesc(
                            user.getId());

            if (!remainingAddresses.isEmpty()) {

                Address newDefault = remainingAddresses.get(0);

                newDefault.setDefaultAddress(true);

                addressRepository.save(newDefault);
            }
        }
    }

    // Set an address as default
    @Override
    public AddressResponse setDefaultAddress(
            String email, Long addressId) {

        User user = getUser(email);

        Address address = addressRepository
                .findByIdAndUserId(addressId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Address not found."));

        makeExistingAddressNonDefault(user.getId());

        address.setDefaultAddress(true);

        Address savedAddress = addressRepository.save(address);

        return mapToResponse(savedAddress);
    }

    // Make existing default address non-default
    private void makeExistingAddressNonDefault(Long userId) {

        addressRepository.findByUserIdAndDefaultAddressTrue(userId)
                .ifPresent(existingAddress -> {

                    existingAddress.setDefaultAddress(false);

                    addressRepository.save(existingAddress);
                });
    }

    // Copy request fields into Address entity
    private void updateAddressFields(
            Address address, AddressRequest request) {

        address.setAddressType(request.getAddressType());
        address.setRecipientName(request.getRecipientName());
        address.setMobileNumber(request.getMobileNumber());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setLandmark(request.getLandmark());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPincode(request.getPincode());
        address.setCountry(request.getCountry());

        // Map location fields
        address.setLatitude(request.getLatitude());
        address.setLongitude(request.getLongitude());
        address.setArea(request.getArea());
    }

    // Convert Address entity into AddressResponse DTO
    private AddressResponse mapToResponse(Address address) {

        AddressResponse response = new AddressResponse();

        response.setAddressId(address.getId());
        response.setAddressType(address.getAddressType());
        response.setRecipientName(address.getRecipientName());
        response.setMobileNumber(address.getMobileNumber());
        response.setAddressLine1(address.getAddressLine1());
        response.setAddressLine2(address.getAddressLine2());
        response.setLandmark(address.getLandmark());
        response.setCity(address.getCity());
        response.setState(address.getState());
        response.setPincode(address.getPincode());
        response.setCountry(address.getCountry());
        response.setDefaultAddress(address.isDefaultAddress());

        // Return map location fields
        response.setLatitude(address.getLatitude());
        response.setLongitude(address.getLongitude());
        response.setArea(address.getArea());

        response.setCreatedAt(address.getCreatedAt());
        response.setUpdatedAt(address.getUpdatedAt());

        return response;
    }
}