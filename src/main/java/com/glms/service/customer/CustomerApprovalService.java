package com.glms.service.customer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.glms.dto.customer.*;
import com.glms.entity.customer.*;
import com.glms.enums.customer.*;
import com.glms.exception.customer.*;
import com.glms.repository.customer.*;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerApprovalService {
    private final CustomerApprovalRepository approvals;
    private final CustomerRepository customers;
    private final CustomerAuditRepository audits;
    private final ObjectMapper mapper;
    private final DeactivationBlockerProvider blockerProvider;
    private final boolean blockerCheckEnabled;

    public CustomerApprovalService(CustomerApprovalRepository approvals, CustomerRepository customers,
                                   CustomerAuditRepository audits, ObjectMapper mapper,
                                   DeactivationBlockerProvider blockerProvider,
                                   @Value("${app.deactivation.blocker-check-enabled:false}") boolean blockerCheckEnabled) {
        this.approvals = approvals;
        this.customers = customers;
        this.audits = audits;
        this.mapper = mapper;
        this.blockerProvider = blockerProvider;
        this.blockerCheckEnabled = blockerCheckEnabled;
    }

    @Transactional(readOnly = true)
    public List<ApprovalResponse> pending() {
        return approvals.findByStatus(ApprovalStatus.PENDING).stream().map(ApprovalResponse::from).toList();
    }

    @Transactional
    public ApprovalResponse approve(Long requestId, String checker, String remarks) {
        CustomerApproval request = findPending(requestId);
        if (request.getMakerId().equalsIgnoreCase(checker))
            throw new BusinessException("Maker and Checker must be different users.");

        Customer customer = customers.findById(request.getCustomerPk())
                .orElseThrow(() -> new NotFoundException("Customer not found for approval request."));
        String oldValue = snapshot(customer);

        try {
            switch (request.getAction()) {
                case CREATE -> {
                    if (customer.getStatus() != CustomerStatus.PENDING_APPROVAL)
                        throw new BusinessException("Customer is not pending creation approval.");
                    customer.setStatus(CustomerStatus.ACTIVE, checker);
                }
                case MODIFY -> {
                    CustomerRequest payload = mapper.readValue(request.getRequestPayload(), CustomerRequest.class);
                    if (!customer.getCustomerId().equalsIgnoreCase(payload.customerId()))
                        throw new BusinessException("Customer ID cannot be changed.");
                    customer.updateDetails(payload.customerName().trim(), payload.customerAddress().trim(),
                            payload.contactPersonName().trim(), payload.contactMobile().trim(),
                            payload.contactEmail().trim(), checker);
                }
                case ACTIVATE -> customer.setStatus(CustomerStatus.ACTIVE, checker);
                case DEACTIVATE -> {
                    if (blockerCheckEnabled) {
                        List<String> blockers = blockerProvider.findBlockers(customer.getId());
                        if (!blockers.isEmpty())
                            throw new BusinessException("Deactivation blocked: " + String.join("; ", blockers));
                    }
                    customer.setStatus(CustomerStatus.INACTIVE, checker);
                }
            }
            customers.save(customer);
            request.approve(checker, remarks);
            approvals.save(request);
            audits.save(new CustomerAudit(customer.getId(), request.getReferenceNo(),
                    request.getAction().name(), checker, oldValue, snapshot(customer), remarks));
            return ApprovalResponse.from(request);
        } catch (com.fasterxml.jackson.core.JsonProcessingException ex) {
            throw new IllegalStateException("Invalid stored approval payload", ex);
        }
    }

    @Transactional
    public ApprovalResponse reject(Long requestId, String checker, String remarks) {
        CustomerApproval request = findPending(requestId);
        if (request.getMakerId().equalsIgnoreCase(checker))
            throw new BusinessException("Maker and Checker must be different users.");
        request.reject(checker, remarks);
        approvals.save(request);

        if (request.getAction() == ApprovalAction.CREATE) {
            Customer customer = customers.findById(request.getCustomerPk())
                    .orElseThrow(() -> new NotFoundException("Customer not found."));
            customer.setStatus(CustomerStatus.DRAFT, checker);
            customers.save(customer);
        }
        return ApprovalResponse.from(request);
    }

    private CustomerApproval findPending(Long id) {
        return approvals.findByIdAndStatus(id, ApprovalStatus.PENDING)
                .orElseThrow(() -> new NotFoundException("Pending approval request not found: " + id));
    }

    private String snapshot(Customer c) {
        try {
            return mapper.writeValueAsString(CustomerResponse.from(c));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to create audit snapshot", e);
        }
    }
}
