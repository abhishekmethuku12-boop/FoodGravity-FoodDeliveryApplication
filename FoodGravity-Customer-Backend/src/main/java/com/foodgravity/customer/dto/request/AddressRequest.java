package com.foodgravity.customer.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;

import com.foodgravity.customer.validation.ValidCoordinates;

import jakarta.validation.constraints.DecimalMax;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@ValidCoordinates
@Getter
@Setter
@NoArgsConstructor
public class AddressRequest {

    @NotBlank(message = "Address type is required")
    @Pattern(
        regexp = "HOME|WORK|OTHER",
        message = "Address type must be HOME, WORK or OTHER"
    )
    private String addressType;

    @NotBlank(message = "Recipient name is required")
    @Size(max = 100, message = "Recipient name cannot exceed 100 characters")
    private String recipientName;

    @NotBlank(message = "Mobile number is required")
    @Pattern(
        regexp = "^[6-9]\\d{9}$",
        message = "Enter a valid 10-digit mobile number"
    )
    private String mobileNumber;

    @NotBlank(message = "Address line 1 is required")
    @Size(max = 150)
    private String addressLine1;

    @Size(max = 150)
    private String addressLine2;

    @Size(max = 100)
    private String landmark;

    @NotBlank(message = "City is required")
    @Size(max = 100)
    private String city;

    @NotBlank(message = "State is required")
    @Size(max = 100)
    private String state;

    @NotBlank(message = "Pincode is required")
    @Pattern(
        regexp = "^[1-9]\\d{5}$",
        message = "Enter a valid 6-digit Indian pincode"
    )
    private String pincode;

    @NotBlank(message = "Country is required")
    @Size(max = 50)
    private String country;

    private boolean defaultAddress;

    @DecimalMin(value = "-90.0", message = "Invalid latitude")
    @DecimalMax(value = "90.0", message = "Invalid latitude")
    private Double latitude;

    @DecimalMin(value = "-180.0", message = "Invalid longitude")
    @DecimalMax(value = "180.0", message = "Invalid longitude")
    private Double longitude;

    @Size(max = 100, message = "Area cannot exceed 100 characters")
    private String area;
}