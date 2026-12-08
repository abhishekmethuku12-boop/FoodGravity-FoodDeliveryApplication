package com.foodgravity.customer.dto.response;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class AddressResponse {

    private Long addressId;

    private String addressType;

    private String recipientName;

    private String mobileNumber;

    private String addressLine1;

    private String addressLine2;

    private String landmark;

    private String city;

    private String state;

    private String pincode;

    private String country;

    private boolean defaultAddress;

    private Double latitude;

    private Double longitude;

    private String area;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}