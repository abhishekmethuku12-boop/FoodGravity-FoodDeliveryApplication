package com.foodgravity.customer.dto.response;

import lombok.AllArgsConstructor;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RegisterResponse {

    private Long userId;

    private String fullName;

    private String email;

    private boolean emailVerified;

    private String message;

	
}