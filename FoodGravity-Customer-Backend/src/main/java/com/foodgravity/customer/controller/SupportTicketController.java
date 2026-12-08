package com.foodgravity.customer.controller;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.foodgravity.customer.dto.request.SupportTicketRequest;
import com.foodgravity.customer.dto.response.ApiResponse;
import com.foodgravity.customer.dto.response.SupportCategoryResponse;
import com.foodgravity.customer.dto.response.SupportTicketResponse;
import com.foodgravity.customer.entity.User;
import com.foodgravity.customer.exception.ResourceNotFoundException;
import com.foodgravity.customer.repository.UserRepository;
import com.foodgravity.customer.service.SupportTicketService;

@RestController
@RequestMapping("/api/v1/support-tickets")
public class SupportTicketController {

    private final SupportTicketService supportTicketService;
    private final UserRepository userRepository;

    public SupportTicketController(
            SupportTicketService supportTicketService,
            UserRepository userRepository) {

        this.supportTicketService = supportTicketService;
        this.userRepository = userRepository;
    }

    // Get logged-in customer ID
    private Long getCurrentCustomerId(Principal principal) {

        String email = principal.getName();

        User customer = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found."));

        return customer.getId();
    }

    // Get all support categories and issues
    @GetMapping("/options")
    public ResponseEntity<ApiResponse<List<SupportCategoryResponse>>> getSupportOptions() {

        List<SupportCategoryResponse> options =
                supportTicketService.getSupportOptions();

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Support options retrieved successfully.",
                        options,
                        LocalDateTime.now()));
    }

    // Submit a support ticket
    @PostMapping
    public ResponseEntity<ApiResponse<SupportTicketResponse>> createTicket(
            Principal principal,
            @Valid @RequestBody SupportTicketRequest request) {

        Long customerId = getCurrentCustomerId(principal);

        SupportTicketResponse ticket =
                supportTicketService.createTicket(customerId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(
                        true,
                        "Support ticket submitted successfully.",
                        ticket,
                        LocalDateTime.now()));
    }

    // Get all support tickets of logged-in customer
    @GetMapping
    public ResponseEntity<ApiResponse<List<SupportTicketResponse>>> getMyTickets(
            Principal principal) {

        Long customerId = getCurrentCustomerId(principal);

        List<SupportTicketResponse> tickets =
                supportTicketService.getMyTickets(customerId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Support tickets retrieved successfully.",
                        tickets,
                        LocalDateTime.now()));
    }

    // Get individual support ticket
    @GetMapping("/{ticketId}")
    public ResponseEntity<ApiResponse<SupportTicketResponse>> getTicketById(
            Principal principal,
            @PathVariable Long ticketId) {

        Long customerId = getCurrentCustomerId(principal);

        SupportTicketResponse ticket =
                supportTicketService.getTicketById(customerId, ticketId);

        return ResponseEntity.ok(
                new ApiResponse<>(
                        true,
                        "Support ticket retrieved successfully.",
                        ticket,
                        LocalDateTime.now()));
    }
}