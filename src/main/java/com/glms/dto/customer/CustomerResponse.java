package com.glms.dto.customer;

import com.glms.entity.customer.Customer;
import com.glms.enums.customer.CustomerStatus;
import java.time.OffsetDateTime;

public record CustomerResponse(Long internalId, String customerId, String customerName,
                               String customerAddress, String contactPersonName,
                               String contactMobile, String contactEmail,
                               CustomerStatus status, String createdBy, OffsetDateTime createdAt,
                               String updatedBy, OffsetDateTime updatedAt, Long version) {
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getCustomerId(), c.getCustomerName(),
                c.getCustomerAddress(), c.getContactPersonName(), c.getContactMobile(),
                c.getContactEmail(), c.getStatus(), c.getCreatedBy(), c.getCreatedAt(),
                c.getUpdatedBy(), c.getUpdatedAt(), c.getVersion());
    }
}
