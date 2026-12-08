package com.foodgravity.customer.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.response.AdminSupportTicketResponse;
import com.foodgravity.customer.entity.SupportStatus;
import com.foodgravity.customer.entity.SupportTicket;
import com.foodgravity.customer.repository.SupportTicketRepository;
import com.foodgravity.customer.service.AdminSupportTicketService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminSupportTicketServiceImpl
        implements AdminSupportTicketService {

    private final SupportTicketRepository supportTicketRepository;

    @Override
    @Transactional(readOnly = true)
    public List<AdminSupportTicketResponse> getAllTickets() {

        return supportTicketRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AdminSupportTicketResponse getTicketById(Long ticketId) {

        SupportTicket ticket = findTicket(ticketId);

        return mapToResponse(ticket);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminSupportTicketResponse> getTicketsByStatus(
            SupportStatus status) {

        return supportTicketRepository
                .findByStatusOrderByCreatedAtDesc(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public AdminSupportTicketResponse updateTicketStatus(
            Long ticketId, SupportStatus status) {

        SupportTicket ticket = findTicket(ticketId);

        ticket.setStatus(status);

        return mapToResponse(supportTicketRepository.save(ticket));
    }

    @Override
    public AdminSupportTicketResponse replyToTicket(
            Long ticketId, String adminReply) {

        SupportTicket ticket = findTicket(ticketId);

        ticket.setAdminReply(adminReply);

        return mapToResponse(supportTicketRepository.save(ticket));
    }

    private SupportTicket findTicket(Long ticketId) {

        return supportTicketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Support ticket not found."));
    }

    private AdminSupportTicketResponse mapToResponse(
            SupportTicket ticket) {

        return new AdminSupportTicketResponse(
                ticket.getId(),
                ticket.getCustomer().getId(),
                ticket.getCustomer().getFullName(),
                ticket.getCustomer().getEmail(),
                ticket.getOrder() != null
                        ? ticket.getOrder().getId() : null,
                ticket.getSubject(),
                ticket.getMessage(),
                ticket.getCategory(),
                ticket.getIssue(),
                ticket.getStatus(),
                ticket.getAdminReply(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt()
        );
    }
}