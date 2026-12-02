package com.glms.controller.account;

import com.glms.dto.account.*;
import com.glms.service.account.AccountService;
import com.glms.dto.customer.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
    public ApiResponse<AccountResponse> submit(@Valid @RequestBody AccountRequest request, Authentication authentication) {
        return ApiResponse.ok("Account submitted for approval", service.submit(request, authentication.getName()));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')")
    public ApiResponse<AccountResponse> get(@PathVariable long id) {
        return ApiResponse.ok("Account details", service.get(id));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')")
    public ApiResponse<?> search(@RequestParam(required=false) String accountNumber,
                                 @RequestParam(required=false) String customerId,
                                 @RequestParam(required=false) String schemeCode,
                                 @RequestParam(required=false) String status) {
        return ApiResponse.ok("Account search results", service.search(accountNumber, customerId, schemeCode, status));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('CHECKER','APPROVER','ADMIN')")
    public ApiResponse<?> pending() {
        return ApiResponse.ok("Pending Account approvals", service.pending());
    }

    @PutMapping("/{id}/decision")
    @PreAuthorize("hasAnyRole('CHECKER','APPROVER','ADMIN')")
    public ApiResponse<AccountResponse> decision(@PathVariable long id,
                                                 @Valid @RequestBody AccountDecisionRequest request, Authentication authentication) {
        return ApiResponse.ok("Approval decision processed", service.decide(id, request, authentication.getName()));
    }
}
