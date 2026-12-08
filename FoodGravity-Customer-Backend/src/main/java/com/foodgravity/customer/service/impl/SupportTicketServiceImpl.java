package com.foodgravity.customer.service.impl;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodgravity.customer.dto.request.SupportTicketRequest;
import com.foodgravity.customer.dto.response.SupportCategoryResponse;
import com.foodgravity.customer.dto.response.SupportIssueOptionResponse;
import com.foodgravity.customer.dto.response.SupportTicketResponse;
import com.foodgravity.customer.entity.Order;
import com.foodgravity.customer.entity.SupportCategory;
import com.foodgravity.customer.entity.SupportIssue;
import com.foodgravity.customer.entity.SupportTicket;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.OrderRepository;
import com.foodgravity.customer.repository.SupportTicketRepository;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.SupportTicketService;

@Service
@Transactional
public class SupportTicketServiceImpl implements SupportTicketService {

    private final SupportTicketRepository supportTicketRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public SupportTicketServiceImpl(
            SupportTicketRepository supportTicketRepository,
            UserRepository userRepository,
            OrderRepository orderRepository) {

        this.supportTicketRepository = supportTicketRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    // Create a new support ticket
    @Override
    public SupportTicketResponse createTicket(
            Long customerId,
            SupportTicketRequest request) {

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found."));

        SupportCategory category = request.getCategory();
        SupportIssue issue = request.getIssue();

        // Validate category and issue combination
        if (issue.getCategory() != category) {
            throw new IllegalArgumentException(
                    "Selected issue does not belong to the selected category.");
        }

        SupportTicket ticket = new SupportTicket();

        ticket.setCustomer(customer);
        ticket.setCategory(category);
        ticket.setIssue(issue);
        ticket.setSubject(request.getSubject().trim());
        ticket.setMessage(request.getMessage().trim());

        // Attach related order if provided
        if (request.getOrderId() != null) {

            Order order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Order not found."));

            // Verify order ownership
            if (!order.getUser().getId().equals(customerId)) {
                throw new IllegalArgumentException(
                        "You cannot select another customer's order.");
            }

            ticket.setOrder(order);
        }

        SupportTicket savedTicket =
                supportTicketRepository.save(ticket);

        return mapToResponse(savedTicket);
    }

    // Get all support tickets of a customer
    @Override
    @Transactional(readOnly = true)
    public List<SupportTicketResponse> getMyTickets(Long customerId) {

        return supportTicketRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get a specific support ticket
    @Override
    @Transactional(readOnly = true)
    public SupportTicketResponse getTicketById(
            Long customerId,
            Long ticketId) {

        SupportTicket ticket = supportTicketRepository
                .findByIdAndCustomerId(ticketId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Support ticket not found."));

        return mapToResponse(ticket);
    }

    // Get all support categories and their issues
    @Override
    @Transactional(readOnly = true)
    public List<SupportCategoryResponse> getSupportOptions() {

        return Arrays.stream(SupportCategory.values())
                .map(category -> {

                    SupportCategoryResponse response =
                            new SupportCategoryResponse();

                    response.setCategory(category);
                    response.setCategoryName(category.getDisplayName());

                    List<SupportIssueOptionResponse> issues =
                            Arrays.stream(SupportIssue.values())
                                    .filter(issue ->
                                            issue.getCategory() == category)
                                    .map(issue -> {

                                        SupportIssueOptionResponse issueResponse =
                                                new SupportIssueOptionResponse();

                                        issueResponse.setIssue(issue);
                                        issueResponse.setIssueName(
                                                issue.getDisplayName());

                                        issueResponse.setSuggestedSolution(
                                                issue.getSuggestedSolution());

                                        return issueResponse;
                                    })
                                    .collect(Collectors.toList());

                    response.setIssues(issues);

                    return response;
                })
                .collect(Collectors.toList());
    }

    // Convert SupportTicket entity into response DTO
    private SupportTicketResponse mapToResponse(SupportTicket ticket) {

        SupportTicketResponse response =
                new SupportTicketResponse();

        response.setTicketId(ticket.getId());

        response.setCategory(ticket.getCategory());

        response.setCategoryName(
                ticket.getCategory().getDisplayName());

        response.setIssue(ticket.getIssue());

        response.setIssueName(
                ticket.getIssue().getDisplayName());

        response.setSubject(ticket.getSubject());

        response.setMessage(ticket.getMessage());

        response.setSuggestedSolution(
                ticket.getIssue().getSuggestedSolution());

        response.setStatus(ticket.getStatus());

        response.setAdminReply(ticket.getAdminReply());

        response.setCreatedAt(ticket.getCreatedAt());

        response.setUpdatedAt(ticket.getUpdatedAt());

        return response;
    }
}