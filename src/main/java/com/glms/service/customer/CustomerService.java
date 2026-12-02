package com.glms.service.customer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.glms.dto.customer.*;
import com.glms.entity.customer.*;
import com.glms.enums.customer.*;
import com.glms.exception.customer.*;
import com.glms.repository.customer.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CustomerService {
    private final CustomerRepository customers;
    private final CustomerApprovalRepository approvals;
    private final CustomerAuditRepository audits;
    private final ObjectMapper mapper;

    public CustomerService(CustomerRepository customers, CustomerApprovalRepository approvals,
                           CustomerAuditRepository audits, ObjectMapper mapper) {
        this.customers = customers;
        this.approvals = approvals;
        this.audits = audits;
        this.mapper = mapper;
    }

    @Transactional
    public CustomerResponse saveDraft(CustomerRequest request, String actor) {
        String businessId = clean(request.customerId());
        Optional<Customer> existing = customers.findByCustomerIdIgnoreCase(businessId);
        if (existing.isPresent()) {
            throw new BusinessException("Customer ID already exists. Use the existing Customer record; do not create a duplicate.");
        }
        Customer c = new Customer(businessId, clean(request.customerName()), clean(request.customerAddress()),
                clean(request.contactPersonName()), clean(request.contactMobile()), clean(request.contactEmail()),
                CustomerStatus.DRAFT, actor);
        return CustomerResponse.from(customers.save(c));
    }

    @Transactional
    public CustomerResponse updateDraft(Long id, CustomerRequest request, String actor) {
        Customer c = get(id);
        if (c.getStatus() != CustomerStatus.DRAFT) {
            throw new BusinessException("Only a Draft Customer can be edited through the draft API.");
        }
        if (!c.getCustomerId().equalsIgnoreCase(clean(request.customerId()))) {
            throw new BusinessException("Customer ID cannot be changed.");
        }
        c.updateDetails(clean(request.customerName()), clean(request.customerAddress()),
                clean(request.contactPersonName()), clean(request.contactMobile()),
                clean(request.contactEmail()), actor);
        return CustomerResponse.from(customers.save(c));
    }

    @Transactional
    public ApprovalResponse submitCreate(Long id, String reason, String actor) {
        Customer c = get(id);
        if (c.getStatus() != CustomerStatus.DRAFT) throw new BusinessException("Only Draft Customer can be submitted.");
        ensureNoPending(c.getId());
        CustomerRequest payload = toRequest(c);
        CustomerApproval approval = new CustomerApproval(c.getId(), ApprovalAction.CREATE,
                write(payload), reason, actor, reference());
        c.setStatus(CustomerStatus.PENDING_APPROVAL, actor);
        customers.save(c);
        return ApprovalResponse.from(approvals.save(approval));
    }

    @Transactional
    public ApprovalResponse submitModify(Long id, CustomerRequest request, String reason, String actor) {
        Customer c = get(id);
        if (c.getStatus() != CustomerStatus.ACTIVE) throw new BusinessException("Only an Active Customer can be modified.");
        if (!c.getCustomerId().equalsIgnoreCase(clean(request.customerId()))) {
            throw new BusinessException("Customer ID cannot be changed.");
        }
        ensureNoPending(c.getId());
        CustomerApproval approval = new CustomerApproval(c.getId(), ApprovalAction.MODIFY,
                write(request), reason, actor, reference());
        return ApprovalResponse.from(approvals.save(approval));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long id) {
        return CustomerResponse.from(get(id));
    }

    @Transactional(readOnly = true)
    public CustomerResponse getByBusinessId(String customerId) {
        return CustomerResponse.from(customers.findByCustomerIdIgnoreCase(customerId)
                .orElseThrow(() -> new NotFoundException("Customer not found: " + customerId)));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> search(String customerId, String customerName, CustomerStatus status) {
        String id = customerId == null ? "" : customerId.trim();
        String name = customerName == null ? "" : customerName.trim();
        return customers.search(id, name, status).stream().map(CustomerResponse::from).toList();
    }

    @Transactional
    public ApprovalResponse submitStatusChange(Long id, boolean activate, String reason, String actor) {
        Customer c = get(id);
        if (activate && c.getStatus() != CustomerStatus.INACTIVE)
            throw new BusinessException("Only an Inactive Customer can be activated.");
        if (!activate && c.getStatus() != CustomerStatus.ACTIVE)
            throw new BusinessException("Only an Active Customer can be deactivated.");
        ensureNoPending(c.getId());
        ApprovalAction action = activate ? ApprovalAction.ACTIVATE : ApprovalAction.DEACTIVATE;
        CustomerApproval approval = new CustomerApproval(c.getId(), action, write(Map.of("reason", reason)),
                reason, actor, reference());
        return ApprovalResponse.from(approvals.save(approval));
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> history(Long id) {
        get(id);
        return audits.findByCustomerPkOrderByActionAtDesc(id).stream().map(a -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("action", a.getAction());
            row.put("actorId", a.getActorId());
            row.put("actionAt", a.getActionAt());
            row.put("referenceNo", a.getReferenceNo());
            row.put("oldValue", a.getOldValue());
            row.put("newValue", a.getNewValue());
            row.put("remarks", a.getRemarks());
            return row;
        }).toList();
    }

    Customer get(Long id) {
        return customers.findById(id).orElseThrow(() -> new NotFoundException("Customer not found: " + id));
    }

    void ensureNoPending(Long customerPk) {
        if (approvals.existsByCustomerPkAndStatus(customerPk, ApprovalStatus.PENDING))
            throw new BusinessException("A pending approval request already exists for this Customer.");
    }

    String write(Object value) {
        try { return mapper.writeValueAsString(value); }
        catch (JsonProcessingException e) { throw new IllegalStateException("Unable to serialize approval payload", e); }
    }

    CustomerRequest toRequest(Customer c) {
        return new CustomerRequest(c.getCustomerId(), c.getCustomerName(), c.getCustomerAddress(),
                c.getContactPersonName(), c.getContactMobile(), c.getContactEmail());
    }

    String clean(String value) { return value == null ? null : value.trim(); }
    String reference() { return "CUS-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(); }
}
