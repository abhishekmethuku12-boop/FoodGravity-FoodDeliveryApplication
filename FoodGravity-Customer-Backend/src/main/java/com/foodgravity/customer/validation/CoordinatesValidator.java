package com.foodgravity.customer.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import com.foodgravity.customer.dto.request.AddressRequest;

public class CoordinatesValidator
        implements ConstraintValidator<ValidCoordinates, AddressRequest> {

    @Override
    public boolean isValid(
            AddressRequest request,
            ConstraintValidatorContext context) {

        if (request == null) {
            return true;
        }

        boolean latitudePresent = request.getLatitude() != null;
        boolean longitudePresent = request.getLongitude() != null;

        return latitudePresent == longitudePresent;
    }
}