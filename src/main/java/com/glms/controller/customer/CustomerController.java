package com.glms.controller.customer;

import com.glms.dto.customer.*;
import com.glms.enums.customer.CustomerStatus;
import com.glms.service.customer.CustomerService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/customers")
@Validated
public class CustomerController {
    private final CustomerService service;

    public CustomerController(CustomerService service) { this.service = service; }

    @PostMapping("/draft")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
    public ApiResponse<CustomerResponse> saveDraft(@Valid @RequestBody CustomerRequest request, Authentication auth) {
        return ApiResponse.ok("Customer draft saved.", service.saveDraft(request, auth.getName()));
    }

    @PutMapping("/{id}/draft")
    @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
    public ApiResponse<CustomerResponse> updateDraft(@PathVariable Long id,
            @Valid @RequestBody CustomerRequest request, Authentication auth) {
        return ApiResponse.ok("Customer draft updated.", service.updateDraft(id, request, auth.getName()));
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
    public ApiResponse<ApprovalResponse> submitCreate(@PathVariable Long id,
            @RequestParam(required = false) @Size(max = 1000) String reason, Authentication auth) {
        return ApiResponse.ok("Customer submitted for approval.", service.submitCreate(id, reason, auth.getName()));
    }

    @PostMapping("/{id}/modify")
    @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
    public ApiResponse<ApprovalResponse> submitModify(@PathVariable Long id,
            @Valid @RequestBody CustomerRequest request,
            @RequestParam(required = false) @Size(max = 1000) String reason, Authentication auth) {
        return ApiResponse.ok("Customer modification submitted for approval.",
                service.submitModify(id, request, reason, auth.getName()));
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
    public ApiResponse<ApprovalResponse> activate(@PathVariable Long id,
            @RequestParam @NotBlank @Size(max = 1000) String reason, Authentication auth) {
        return ApiResponse.ok("Activation submitted for approval.",
                service.submitStatusChange(id, true, reason, auth.getName()));
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
    public ApiResponse<ApprovalResponse> deactivate(@PathVariable Long id,
            @RequestParam @NotBlank @Size(max = 1000) String reason, Authentication auth) {
        return ApiResponse.ok("Deactivation submitted for approval.",
                service.submitStatusChange(id, false, reason, auth.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')")
    public ApiResponse<CustomerResponse> get(@PathVariable Long id) {
        return ApiResponse.ok("Customer details fetched.", service.getCustomer(id));
    }

    @GetMapping("/by-business-id/{customerId}")
    @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')")
    public ApiResponse<CustomerResponse> getByBusinessId(@PathVariable String customerId) {
        return ApiResponse.ok("Customer details fetched.", service.getByBusinessId(customerId));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')")
    public ApiResponse<List<CustomerResponse>> search(
            @RequestParam(defaultValue = "") String customerId,
            @RequestParam(defaultValue = "") String customerName,
            @RequestParam(required = false) CustomerStatus status) {
        return ApiResponse.ok("Customer search completed.", service.search(customerId, customerName, status));
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')")
    public ApiResponse<List<Map<String, Object>>> history(@PathVariable Long id) {
        return ApiResponse.ok("Customer audit history fetched.", service.history(id));
    }
}
