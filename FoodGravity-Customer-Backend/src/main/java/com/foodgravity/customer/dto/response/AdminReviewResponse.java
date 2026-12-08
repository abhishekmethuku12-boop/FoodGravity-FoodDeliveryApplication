package com.foodgravity.customer.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdminReviewResponse {

    private Long id;

    private Long userId;

    private String customerName;

    private Long foodId;

    private String foodName;

    private Integer rating;

    private String comment;

    private LocalDateTime createdAt;
}