package com.glms.entity.customer;

import com.glms.enums.customer.ApprovalAction;
import com.glms.enums.customer.ApprovalStatus;

import java.time.OffsetDateTime;



public class CustomerApproval {
    
    
    
    
    private Long id;

    
    private Long customerPk;

    
    
    private ApprovalAction action;

    
    
    private ApprovalStatus status;

    
    
    private String requestPayload;

    
    private String reason;

    
    private String makerId;

    
    private OffsetDateTime makerAt;

    
    private String checkerId;

    
    private OffsetDateTime checkerAt;

    
    private String checkerRemarks;

    
    private String referenceNo;

    protected CustomerApproval() {}

    public CustomerApproval(Long customerPk, ApprovalAction action, String requestPayload,
                            String reason, String makerId, String referenceNo) {
        this.customerPk = customerPk;
        this.action = action;
        this.status = ApprovalStatus.PENDING;
        this.requestPayload = requestPayload;
        this.reason = reason;
        this.makerId = makerId;
        this.makerAt = OffsetDateTime.now();
        this.referenceNo = referenceNo;
    }

    public void approve(String checker, String remarks) {
        this.status = ApprovalStatus.APPROVED;
        this.checkerId = checker;
        this.checkerAt = OffsetDateTime.now();
        this.checkerRemarks = remarks;
    }

    public void reject(String checker, String remarks) {
        this.status = ApprovalStatus.REJECTED;
        this.checkerId = checker;
        this.checkerAt = OffsetDateTime.now();
        this.checkerRemarks = remarks;
    }

    public void setId(Long v){this.id=v;}
    public void setStatus(ApprovalStatus v){this.status=v;}
    public void setCheckerId(String v){this.checkerId=v;}
    public void setCheckerAt(OffsetDateTime v){this.checkerAt=v;}
    public void setCheckerRemarks(String v){this.checkerRemarks=v;}
    public void setMakerAt(OffsetDateTime v){this.makerAt=v;}
    public Long getId() { return id; }
    public Long getCustomerPk() { return customerPk; }
    public ApprovalAction getAction() { return action; }
    public ApprovalStatus getStatus() { return status; }
    public String getRequestPayload() { return requestPayload; }
    public String getReason() { return reason; }
    public String getMakerId() { return makerId; }
    public OffsetDateTime getMakerAt() { return makerAt; }
    public String getCheckerId() { return checkerId; }
    public OffsetDateTime getCheckerAt() { return checkerAt; }
    public String getCheckerRemarks() { return checkerRemarks; }
    public String getReferenceNo() { return referenceNo; }
}
