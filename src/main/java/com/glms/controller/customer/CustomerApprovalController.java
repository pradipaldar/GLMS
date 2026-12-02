package com.glms.controller.customer;

import com.glms.dto.customer.*;
import com.glms.service.customer.CustomerApprovalService;
import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/approvals")
public class CustomerApprovalController {
    private final CustomerApprovalService service;

    public CustomerApprovalController(CustomerApprovalService service) { this.service = service; }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('CHECKER','APPROVER','ADMIN')")
    public ApiResponse<java.util.List<ApprovalResponse>> pending() {
        return ApiResponse.ok("Pending approvals fetched.", service.pending());
    }

    @PostMapping("/{requestId}/approve")
    @PreAuthorize("hasAnyRole('CHECKER','APPROVER','ADMIN')")
    public ApiResponse<ApprovalResponse> approve(@PathVariable Long requestId,
            @Valid @RequestBody ApprovalDecisionRequest request, Authentication auth) {
        return ApiResponse.ok("Request approved.", service.approve(requestId, auth.getName(), request.remarks()));
    }

    @PostMapping("/{requestId}/reject")
    @PreAuthorize("hasAnyRole('CHECKER','APPROVER','ADMIN')")
    public ApiResponse<ApprovalResponse> reject(@PathVariable Long requestId,
            @Valid @RequestBody ApprovalDecisionRequest request, Authentication auth) {
        return ApiResponse.ok("Request rejected.", service.reject(requestId, auth.getName(), request.remarks()));
    }
}
