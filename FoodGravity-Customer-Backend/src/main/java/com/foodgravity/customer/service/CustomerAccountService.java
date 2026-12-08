package com.foodgravity.customer.service;

import com.foodgravity.customer.dto.request.ChangePasswordRequest;

public interface CustomerAccountService {

    void changePassword(String email, ChangePasswordRequest request);

}