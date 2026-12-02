package com.glms.service.scheme;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.glms.dto.scheme.*;
import com.glms.enums.scheme.*;
import com.glms.repository.scheme.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;

import java.util.*;

@Service
public class SchemeMasterService {
    private final SchemeMasterRepository schemes;
    private final SchemeApprovalRepository approvals;
    private final ObjectMapper mapper;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public SchemeMasterService(SchemeMasterRepository schemes, SchemeApprovalRepository approvals, ObjectMapper mapper) {
        this.schemes=schemes; this.approvals=approvals; this.mapper=mapper;
    }

    @Transactional
    public SchemeMasterResponse saveDraft(SchemeMasterRequest req, String maker) {
        validate(req);
        req.setStatus("DRAFT");
        Long id=schemes.insertScheme(req);
        return schemes.getSchemeById(id).orElseThrow();
    }

    @Transactional
    public ApprovalResponse submitCreate(Long id, String reason, String maker) {
        SchemeMasterResponse current=get(id);
        if (!"DRAFT".equalsIgnoreCase(current.getStatus())) throw new IllegalArgumentException("Only DRAFT schemes can be submitted.");
        ensureNoPending(id);
        SchemeMasterRequest payload=toRequest(current);
        schemes.updateScheme(id, withStatus(payload,"PENDING_APPROVAL"));
        Long approvalId=approvals.create(id, ApprovalAction.CREATE, write(payload), reason, maker);
        return approvals.pending().stream().filter(a->a.approvalId().equals(approvalId)).findFirst().orElseThrow();
    }

    @Transactional
    public ApprovalResponse submitModify(Long id, SchemeMasterRequest req, String reason, String maker) {
        SchemeMasterResponse current=get(id);
        if (!"ACTIVE".equalsIgnoreCase(current.getStatus())) throw new IllegalArgumentException("Only ACTIVE schemes can be modified.");
        validate(req);
        if (!Objects.equals(current.getSchemeCode(), req.getSchemeCode())) throw new IllegalArgumentException("Scheme code cannot be changed.");
        ensureNoPending(id);
        Long approvalId=approvals.create(id, ApprovalAction.MODIFY, write(req), reason, maker);
        return approvals.pending().stream().filter(a->a.approvalId().equals(approvalId)).findFirst().orElseThrow();
    }

    @Transactional(readOnly=true)
    public SchemeSearchResponse searchSchemes(SchemeSearchRequest request) {
        int page=request.getPage(), size=request.getSize();
        if(page<0 || size<1 || size>100) throw new IllegalArgumentException("Invalid page or size.");
        List<SchemeMasterResponse> records=schemes.searchSchemes(request,page,size);
        long total=schemes.countSchemes(request);
        return new SchemeSearchResponse(records,total,page,size);
    }
    @Transactional(readOnly=true)
    public Optional<SchemeMasterResponse> getSchemeById(Long id) { return schemes.getSchemeById(id); }
    @Transactional(readOnly=true)
    public SchemeMasterResponse get(Long id) {
        return schemes.getSchemeById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Scheme not found: "+id));
    }
    @Transactional(readOnly=true)
    public List<ApprovalResponse> pending() { return approvals.pending(); }
    @Transactional(readOnly=true)
    public List<Map<String,Object>> history(Long id) { get(id); return approvals.history(id); }

    @Transactional
    public ApprovalResponse approve(Long approvalId, String checker, String remarks) {
        ApprovalResponse a=approvals.findPending(approvalId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Pending approval not found."));
        if(a.makerId().equalsIgnoreCase(checker)) throw new IllegalArgumentException("Maker and Checker must be different users.");
        SchemeMasterResponse before=get(a.schemeId());
        try {
            SchemeMasterRequest req=mapper.readValue(approvals.payload(approvalId),SchemeMasterRequest.class);
            if(a.action()==ApprovalAction.CREATE) req.setStatus("ACTIVE");
            else req.setStatus(before.getStatus());
            validate(req);
            schemes.updateScheme(a.schemeId(),req);
            approvals.decide(approvalId,ApprovalStatus.APPROVED,checker,remarks);
            approvals.audit(a.schemeId(),a.referenceNo(),a.action().name(),checker,
                mapper.writeValueAsString(before),mapper.writeValueAsString(schemes.getSchemeById(a.schemeId()).orElseThrow()),remarks);
            return new ApprovalResponse(a.approvalId(),a.schemeId(),a.action(),ApprovalStatus.APPROVED,a.makerId(),a.makerAt(),checker,java.time.OffsetDateTime.now(),remarks,a.referenceNo(),a.reason());
        } catch(Exception e) { if(e instanceof RuntimeException re) throw re; throw new IllegalStateException("Unable to process approval payload",e); }
    }

    @Transactional
    public ApprovalResponse reject(Long approvalId, String checker, String remarks) {
        ApprovalResponse a=approvals.findPending(approvalId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Pending approval not found."));
        if(a.makerId().equalsIgnoreCase(checker)) throw new IllegalArgumentException("Maker and Checker must be different users.");
        approvals.decide(approvalId,ApprovalStatus.REJECTED,checker,remarks);
        if(a.action()==ApprovalAction.CREATE) {
            SchemeMasterResponse c=get(a.schemeId());
            schemes.updateScheme(a.schemeId(),withStatus(toRequest(c),"DRAFT"));
        }
        return new ApprovalResponse(a.approvalId(),a.schemeId(),a.action(),ApprovalStatus.REJECTED,a.makerId(),a.makerAt(),checker,java.time.OffsetDateTime.now(),remarks,a.referenceNo(),a.reason());
    }

    private void ensureNoPending(Long id) { if(approvals.hasPending(id)) throw new IllegalArgumentException("A pending approval already exists for this Scheme."); }
    private String write(Object o) { try{return mapper.writeValueAsString(o);}catch(Exception e){throw new IllegalStateException(e);} }
    private SchemeMasterRequest toRequest(SchemeMasterResponse r) {
        SchemeMasterRequest q=new SchemeMasterRequest(); q.setSchemeMode(r.getSchemeMode());q.setPfmsModelType(r.getPfmsModelType());q.setSchemeType(r.getSchemeType());q.setSchemeName(r.getSchemeName());q.setSchemeCode(r.getSchemeCode());q.setStatus(r.getStatus());q.setStateContribution(r.getStateContribution());q.setCentralContribution(r.getCentralContribution());q.setDocumentUpload(r.getDocumentUpload());q.setRemarks1(r.getRemarks1());return q;
    }
    private SchemeMasterRequest withStatus(SchemeMasterRequest r,String status){r.setStatus(status);return r;}

    private void validate(SchemeMasterRequest r) {
        if(r==null) throw new IllegalArgumentException("Scheme request is required.");
        if(r.getSchemeMode()==null) throw new IllegalArgumentException("Scheme mode is required.");
        String mode=r.getSchemeMode().trim().toUpperCase(); if(!mode.equals("PFMS")&&!mode.equals("NON-PFMS")) throw new IllegalArgumentException("Scheme mode must be PFMS or NON-PFMS."); r.setSchemeMode(mode);
        if(r.getSchemeName()==null||r.getSchemeName().isBlank()) throw new IllegalArgumentException("Scheme name is required.");
        if(r.getSchemeCode()==null||r.getSchemeCode().isBlank()) throw new IllegalArgumentException("Scheme code is required.");
        if(mode.equals("PFMS")) {if(r.getPfmsModelType()==null||r.getPfmsModelType().isBlank()||r.getSchemeType()==null||r.getSchemeType().isBlank()) throw new IllegalArgumentException("PFMS model type and scheme type are required.");}
        else {r.setPfmsModelType(null);r.setSchemeType(null);}
        if(r.getStateContribution()==null||r.getCentralContribution()==null||r.getStateContribution().compareTo(BigDecimal.ZERO)<0||r.getStateContribution().compareTo(HUNDRED)>0||r.getCentralContribution().compareTo(BigDecimal.ZERO)<0||r.getCentralContribution().compareTo(HUNDRED)>0||r.getStateContribution().add(r.getCentralContribution()).compareTo(HUNDRED)!=0) throw new IllegalArgumentException("State and central contributions must each be 0-100 and total 100.");
    }
}
