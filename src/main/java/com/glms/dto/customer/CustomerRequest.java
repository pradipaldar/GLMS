package com.glms.dto.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
        @NotBlank @Size(max = 50) String customerId,
        @NotBlank @Size(max = 200) String customerName,
        @NotBlank @Size(max = 1000) String customerAddress,
        @NotBlank @Size(max = 150) String contactPersonName,
        @NotBlank @Pattern(regexp = "^[0-9]{10}$", message = "Contact mobile must contain exactly 10 digits") String contactMobile,
        @NotBlank @Email @Size(max = 254) String contactEmail
) {}
