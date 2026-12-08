package com.foodgravity.customer.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminCustomerResponse {

    private Long id;
    private String name;
    private String email;
    private String mobileNumber;
    private boolean emailVerified;
    private LocalDateTime createdAt;
}