package com.glms.controller.component;
import com.glms.dto.component.*;
import com.glms.service.component.ComponentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import java.util.List;
@RestController
@RequestMapping("/api/v1/components")
public class ComponentController {
 private final ComponentService service;
 public ComponentController(ComponentService service){this.service=service;}
 @PostMapping("/draft") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
 public ApiResponse<ComponentResponse> createDraft(@Valid @RequestBody ComponentRequest r,Authentication auth){return ApiResponse.ok("Component draft saved.",service.createDraft(r,auth.getName()));}
 @PutMapping("/{id}/draft") @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
 public ApiResponse<ComponentResponse> updateDraft(@PathVariable Long id,@Valid @RequestBody ComponentRequest r,Authentication auth){return ApiResponse.ok("Component draft updated.",service.updateDraft(id,r,auth.getName()));}
 @PostMapping("/{id}/submit") @PreAuthorize("hasAnyRole('MAKER','ADMIN')")
 public ApiResponse<String> submit(@PathVariable Long id,Authentication auth){service.submit(id,auth.getName());return ApiResponse.ok("Component submitted for Checker approval.","PENDING_APPROVAL");}
 @GetMapping("/{id}") @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')") public ApiResponse<ComponentResponse> get(@PathVariable Long id){return ApiResponse.ok("Component fetched.",service.get(id));}
 @GetMapping("/search") @PreAuthorize("hasAnyRole('MAKER','CHECKER','APPROVER','ADMIN','VIEWER')") public ApiResponse<List<ComponentResponse>> search(@RequestParam(defaultValue="")String componentId,@RequestParam(defaultValue="")String name,@RequestParam(required=false)String mappedTo,@RequestParam(required=false)String status){return ApiResponse.ok("Component search completed.",service.search(componentId,name,mappedTo,status));}
}
