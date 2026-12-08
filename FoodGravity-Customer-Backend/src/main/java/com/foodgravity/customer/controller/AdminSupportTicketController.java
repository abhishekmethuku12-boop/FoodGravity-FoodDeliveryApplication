package com.foodgravity.customer.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.foodgravity.customer.dto.response.AdminSupportTicketResponse;
import com.foodgravity.customer.entity.SupportStatus;
import com.foodgravity.customer.service.AdminSupportTicketService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/support-tickets")
@RequiredArgsConstructor
public class AdminSupportTicketController {

    private final AdminSupportTicketService adminSupportTicketService;

    // Get all tickets
    @GetMapping
    public ResponseEntity<List<AdminSupportTicketResponse>> getAllTickets() {

        return ResponseEntity.ok(
                adminSupportTicketService.getAllTickets());
    }

    // Get ticket by ID
    @GetMapping("/{ticketId}")
    public ResponseEntity<AdminSupportTicketResponse> getTicketById(
            @PathVariable Long ticketId) {

        return ResponseEntity.ok(
                adminSupportTicketService.getTicketById(ticketId));
    }

    // Get tickets by status
    @GetMapping("/status/{status}")
    public ResponseEntity<List<AdminSupportTicketResponse>> getTicketsByStatus(
            @PathVariable SupportStatus status) {

        return ResponseEntity.ok(
                adminSupportTicketService.getTicketsByStatus(status));
    }

    // Update ticket status
    @PatchMapping("/{ticketId}/status")
    public ResponseEntity<AdminSupportTicketResponse> updateTicketStatus(
            @PathVariable Long ticketId,
            @RequestParam SupportStatus status) {

        return ResponseEntity.ok(
                adminSupportTicketService.updateTicketStatus(
                        ticketId, status));
    }

    // Reply to customer ticket
    @PatchMapping("/{ticketId}/reply")
    public ResponseEntity<AdminSupportTicketResponse> replyToTicket(
            @PathVariable Long ticketId,
            @RequestBody String adminReply) {

        return ResponseEntity.ok(
                adminSupportTicketService.replyToTicket(
                        ticketId, adminReply));
    }
}