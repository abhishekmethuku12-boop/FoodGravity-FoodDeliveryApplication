package com.foodgravity.customer.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodgravity.customer.entity.SupportStatus;
import com.foodgravity.customer.entity.SupportTicket;

public interface SupportTicketRepository
        extends JpaRepository<SupportTicket, Long> {

    // Get all support tickets belonging to a customer
    List<SupportTicket> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    // Find a particular ticket belonging to a customer
    Optional<SupportTicket> findByIdAndCustomerId(
            Long ticketId,
            Long customerId);
    
    List<SupportTicket> findAllByOrderByCreatedAtDesc();

    List<SupportTicket> findByStatusOrderByCreatedAtDesc(
            SupportStatus status);
}