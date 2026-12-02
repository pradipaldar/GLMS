package com.glms.entity.customer;

import com.glms.enums.customer.CustomerStatus;

import java.time.OffsetDateTime;

public class Customer {
    
    
    
    
    private Long id;

    
    private String customerId;

    
    private String customerName;

    
    private String customerAddress;

    
    private String contactPersonName;

    
    private String contactMobile;

    
    private String contactEmail;

    
    
    private CustomerStatus status;

    
    private String createdBy;

    
    private OffsetDateTime createdAt;

    
    private String updatedBy;

    
    private OffsetDateTime updatedAt;

    
    
    private Long version;

    protected Customer() {}

    public Customer(String customerId, String customerName, String customerAddress,
                    String contactPersonName, String contactMobile, String contactEmail,
                    CustomerStatus status, String createdBy) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerAddress = customerAddress;
        this.contactPersonName = contactPersonName;
        this.contactMobile = contactMobile;
        this.contactEmail = contactEmail;
        this.status = status;
        this.createdBy = createdBy;
        this.createdAt = OffsetDateTime.now();
        this.version = 0L;
    }

    public void updateDetails(String customerName, String customerAddress, String contactPersonName,
                              String contactMobile, String contactEmail, String actor) {
        this.customerName = customerName;
        this.customerAddress = customerAddress;
        this.contactPersonName = contactPersonName;
        this.contactMobile = contactMobile;
        this.contactEmail = contactEmail;
        touch(actor);
    }

    public void setStatus(CustomerStatus status, String actor) {
        this.status = status;
        touch(actor);
    }

    private void touch(String actor) {
        this.updatedBy = actor;
        this.updatedAt = OffsetDateTime.now();
    }

    public void setId(Long id) { this.id=id; }
    public void setVersion(Long version) { this.version=version; }
    public void setCreatedAt(OffsetDateTime v){this.createdAt=v;}
    public void setUpdatedAt(OffsetDateTime v){this.updatedAt=v;}
    public void setUpdatedBy(String v){this.updatedBy=v;}
    public void setStatus(CustomerStatus v){this.status=v;}
    public Long getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getCustomerAddress() { return customerAddress; }
    public String getContactPersonName() { return contactPersonName; }
    public String getContactMobile() { return contactMobile; }
    public String getContactEmail() { return contactEmail; }
    public CustomerStatus getStatus() { return status; }
    public String getCreatedBy() { return createdBy; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public String getUpdatedBy() { return updatedBy; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }
}
