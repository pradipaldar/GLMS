package com.glms.dto.component;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
public record ComponentRequest(
 @NotBlank @Size(max=50) String componentCode,
 @NotBlank @Size(max=200) String componentName,
 @Size(max=1000) String description,
 List<@NotBlank @Size(max=50) String> applicableSchemeIds,
 List<@NotBlank @Size(max=50) String> applicableCustomerIds,
 @NotNull LocalDate effectiveFrom,
 LocalDate effectiveTo
) {
 @AssertTrue(message="Effective To must be on or after Effective From")
 public boolean isEffectiveDateRangeValid(){return effectiveFrom==null||effectiveTo==null||!effectiveTo.isBefore(effectiveFrom);}
 @AssertTrue(message="At least one Scheme or Customer mapping is required")
 public boolean isAtLeastOneMappingPresent(){return (applicableSchemeIds!=null&&!applicableSchemeIds.isEmpty())||(applicableCustomerIds!=null&&!applicableCustomerIds.isEmpty());}
}
