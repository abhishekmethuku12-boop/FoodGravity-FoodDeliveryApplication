package com.foodgravity.customer.service;

import java.util.List;

import com.foodgravity.customer.dto.response.AdminSupportTicketResponse;
import com.foodgravity.customer.entity.SupportStatus;

public interface AdminSupportTicketService {

    List<AdminSupportTicketResponse> getAllTickets();

    AdminSupportTicketResponse getTicketById(Long ticketId);

    List<AdminSupportTicketResponse> getTicketsByStatus(
            SupportStatus status);

    AdminSupportTicketResponse updateTicketStatus(
            Long ticketId, SupportStatus status);

    AdminSupportTicketResponse replyToTicket(
            Long ticketId, String adminReply);
}