package com.foodgravity.customer.service;

import com.foodgravity.customer.dto.request.DeliveryQuoteRequest;
import com.foodgravity.customer.dto.response.DeliveryQuoteResponse;

public interface DeliveryQuoteService {

    DeliveryQuoteResponse getDeliveryQuote(DeliveryQuoteRequest request);
}