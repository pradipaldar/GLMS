package com.glms.dto.account;
import java.time.LocalDate; import java.time.OffsetDateTime; import java.util.List;
public record AccountResponse(Long accountId,String accountNumber,String accountName,String accountType,String purpose,String ifsc,String branchCode,String currency,List<String> customerIds,List<String> schemeCodes,Boolean defaultForPurpose,LocalDate effectiveFrom,LocalDate effectiveTo,String status,String cbsStatus,String makerId,String checkerId,String remarks,OffsetDateTime createdAt,OffsetDateTime updatedAt) {}
