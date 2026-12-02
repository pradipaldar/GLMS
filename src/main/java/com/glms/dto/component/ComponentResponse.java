package com.glms.dto.component;
import com.glms.entity.component.ComponentStatus;
import java.time.*;
import java.util.List;
public record ComponentResponse(Long id,String componentId,String componentCode,String componentName,
 String description,boolean hasSubComponents,List<String> applicableSchemeIds,List<String> applicableCustomerIds,
 LocalDate effectiveFrom,LocalDate effectiveTo,ComponentStatus status,String createdBy,OffsetDateTime createdAt,
 String updatedBy,OffsetDateTime updatedAt,Long version) {}
