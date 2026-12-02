package com.glms.dto.scheme;
import com.glms.enums.scheme.*;
import java.time.OffsetDateTime;
public record ApprovalResponse(Long approvalId, Long schemeId, ApprovalAction action, ApprovalStatus status,
 String makerId, OffsetDateTime makerAt, String checkerId, OffsetDateTime checkerAt,
 String checkerRemarks, String referenceNo, String reason) {}
