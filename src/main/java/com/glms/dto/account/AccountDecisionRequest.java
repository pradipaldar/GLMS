package com.glms.dto.account;

import jakarta.validation.constraints.NotBlank;

public record AccountDecisionRequest(@NotBlank String action, @NotBlank String remarks) {}
