package com.glms.dto.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ApprovalDecisionRequest(@NotBlank @Size(max = 1000) String remarks) {}
