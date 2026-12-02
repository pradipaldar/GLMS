package com.glms.controller.scheme;

import com.glms.dto.scheme.*;
import com.glms.service.scheme.SchemeMasterService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/scheme-master")
public class SchemeMasterController {
    private final SchemeMasterService service;
    public SchemeMasterController(SchemeMasterService service){this.service=service;}

    @PostMapping("/draft")
    @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> saveDraft(
            @Valid @RequestBody SchemeMasterRequest request,
            Authentication auth) {

        String createdBy = auth.getName();

        SchemeMasterResponse saved =
                service.saveDraft(request, createdBy);

        return Map.of(
                "status", "SUCCESS",
                "message", "Scheme draft saved.",
                "schemeId", saved.getId(),
                "scheme", saved
        );
    }

    @PostMapping("/{id}/submit")
    @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
    public ApprovalResponse submit(@PathVariable Long id,@RequestParam(required=false) @Size(max=1000) String reason,Authentication auth) {
        return service.submitCreate(id,reason,auth.getName());
    }

    @PostMapping("/{id}/modify")
    @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
    public ApprovalResponse modify(@PathVariable Long id,@RequestBody SchemeMasterRequest request,
            @RequestParam(required=false) @Size(max=1000) String reason,Authentication auth) {
        return service.submitModify(id,request,reason,auth.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')")
    public SchemeSearchResponse search(@ModelAttribute SchemeSearchRequest request){return service.searchSchemes(request);}

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')")
    public SchemeMasterResponse get(@PathVariable Long id){return service.get(id);}

    @GetMapping("/{id}/history")
    @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')")
    public List<Map<String,Object>> history(@PathVariable Long id){return service.history(id);}
}
