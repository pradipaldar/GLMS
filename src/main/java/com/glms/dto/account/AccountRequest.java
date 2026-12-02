package com.glms.dto.account;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
public record AccountRequest(
 @NotBlank @Size(max=35) String accountNumber,
 @NotBlank @Size(max=250) String accountName,
 @NotBlank @Size(max=40) String accountType,
 @NotBlank String purpose,
 @NotBlank @Size(max=11) String ifsc,
 @NotBlank @Size(max=20) String branchCode,
 @NotBlank @Size(max=3) String currency,
 @NotEmpty List<@NotBlank String> customerIds,
 @NotEmpty List<@NotBlank String> schemeCodes,
 Boolean defaultForPurpose,
 @NotNull LocalDate effectiveFrom,
 LocalDate effectiveTo,
 String remarks) {}
