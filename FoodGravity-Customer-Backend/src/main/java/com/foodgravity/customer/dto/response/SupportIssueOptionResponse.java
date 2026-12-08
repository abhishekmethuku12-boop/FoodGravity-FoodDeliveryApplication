package com.foodgravity.customer.dto.response;

import com.foodgravity.customer.entity.SupportIssue;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class SupportIssueOptionResponse {

    private SupportIssue issue;

    private String issueName;

    private String suggestedSolution;
}