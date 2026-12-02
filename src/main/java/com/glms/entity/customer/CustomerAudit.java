package com.glms.entity.customer;

import java.time.OffsetDateTime;

public class CustomerAudit {

    private Long id;
    private Long customerPk;
    private String referenceNo;
    private String action;
    private String actorId;
    private OffsetDateTime actionAt;
    private String oldValue;
    private String newValue;
    private String remarks;

    protected CustomerAudit() {
    }

    public CustomerAudit(Long customerPk, String referenceNo, String action, String actorId,
                         String oldValue, String newValue, String remarks) {
        this.customerPk = customerPk;
        this.referenceNo = referenceNo;
        this.action = action;
        this.actorId = actorId;
        this.actionAt = OffsetDateTime.now();
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.remarks = remarks;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerPk() {
        return customerPk;
    }

    public String getReferenceNo() {
        return referenceNo;
    }

    public String getAction() {
        return action;
    }

    public String getActorId() {
        return actorId;
    }

    public OffsetDateTime getActionAt() {
        return actionAt;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setActionAt(OffsetDateTime actionAt) {
        this.actionAt = actionAt;
    }
}
