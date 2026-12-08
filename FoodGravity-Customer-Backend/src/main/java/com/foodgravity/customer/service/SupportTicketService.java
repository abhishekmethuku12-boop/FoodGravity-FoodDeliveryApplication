package com.foodgravity.customer.service;

import java.util.List;

import com.foodgravity.customer.dto.request.SupportTicketRequest;
import com.foodgravity.customer.dto.response.SupportCategoryResponse;
import com.foodgravity.customer.dto.response.SupportTicketResponse;

public interface SupportTicketService {

    // Submit a new support ticket
    SupportTicketResponse createTicket(
            Long customerId,
            SupportTicketRequest request);

    // Get all support tickets of a customer
    List<SupportTicketResponse> getMyTickets(Long customerId);

    // Get details of a specific support ticket
    SupportTicketResponse getTicketById(
            Long customerId,
            Long ticketId);
    
    List<SupportCategoryResponse> getSupportOptions();
}