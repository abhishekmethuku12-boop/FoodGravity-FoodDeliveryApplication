package com.foodgravity.customer.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.foodgravity.customer.entity.PasswordResetOtp;

public interface PasswordResetOtpRepository extends JpaRepository<PasswordResetOtp, Long> {

    Optional<PasswordResetOtp> findTopByUser_IdAndUsedFalseOrderByCreatedAtDesc(Long userId);

    void deleteByUser_Id(Long userId);
}