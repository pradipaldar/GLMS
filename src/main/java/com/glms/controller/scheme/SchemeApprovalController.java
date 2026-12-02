package com.glms.controller.scheme;
import com.glms.dto.scheme.*;
import com.glms.service.scheme.SchemeMasterService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/scheme-approvals")
public class SchemeApprovalController {
    private final SchemeMasterService service;
    public SchemeApprovalController(SchemeMasterService service){this.service=service;}
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('CHECKER','APPROVER','ADMIN')")
    public List<ApprovalResponse> pending(){return service.pending();}
    @PostMapping("/{approvalId}/approve")
    @PreAuthorize("hasAnyRole('CHECKER','APPROVER','ADMIN')")
    public ApprovalResponse approve(@PathVariable Long approvalId,@Valid @RequestBody ApprovalDecisionRequest req,Authentication auth){
        return service.approve(approvalId,auth.getName(),req.remarks());
    }
    @PostMapping("/{approvalId}/reject")
    @PreAuthorize("hasAnyRole('CHECKER','APPROVER','ADMIN')")
    public ApprovalResponse reject(@PathVariable Long approvalId,@Valid @RequestBody ApprovalDecisionRequest req,Authentication auth){
        return service.reject(approvalId,auth.getName(),req.remarks());
    }
}
