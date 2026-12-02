package com.glms.dto.customer;

import com.glms.entity.customer.CustomerApproval;
import com.glms.enums.customer.ApprovalAction;
import com.glms.enums.customer.ApprovalStatus;
import java.time.OffsetDateTime;

public record ApprovalResponse(Long requestId, String referenceNo, Long customerInternalId,
                               ApprovalAction action, ApprovalStatus status, String makerId,
                               OffsetDateTime makerAt, String checkerId, OffsetDateTime checkerAt,
                               String reason, String checkerRemarks) {
    public static ApprovalResponse from(CustomerApproval a) {
        return new ApprovalResponse(a.getId(), a.getReferenceNo(), a.getCustomerPk(),
                a.getAction(), a.getStatus(), a.getMakerId(), a.getMakerAt(),
                a.getCheckerId(), a.getCheckerAt(), a.getReason(), a.getCheckerRemarks());
    }
}
