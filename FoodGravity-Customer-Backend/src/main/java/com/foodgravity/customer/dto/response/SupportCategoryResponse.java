package com.foodgravity.customer.dto.response;

import java.util.List;

import com.foodgravity.customer.entity.SupportCategory;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SupportCategoryResponse {

    private SupportCategory category;

    private String categoryName;

    private List<SupportIssueOptionResponse> issues;
}