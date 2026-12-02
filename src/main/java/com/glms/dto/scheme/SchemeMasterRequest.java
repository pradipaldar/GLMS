
package com.glms.dto.scheme;

import java.math.BigDecimal;

public class SchemeMasterRequest {

    private String schemeMode;
    private String pfmsModelType;
    private String schemeType;
    private String schemeName;
    private String schemeCode;
    private String status;
    private BigDecimal stateContribution;
    private BigDecimal centralContribution;
    private String documentUpload;
    private String remarks1;

    public String getSchemeMode() {
        return schemeMode;
    }

    public void setSchemeMode(String schemeMode) {
        this.schemeMode = schemeMode;
    }

    public String getPfmsModelType() {
        return pfmsModelType;
    }

    public void setPfmsModelType(String pfmsModelType) {
        this.pfmsModelType = pfmsModelType;
    }

    public String getSchemeType() {
        return schemeType;
    }

    public void setSchemeType(String schemeType) {
        this.schemeType = schemeType;
    }

    public String getSchemeName() {
        return schemeName;
    }

    public void setSchemeName(String schemeName) {
        this.schemeName = schemeName;
    }

    public String getSchemeCode() {
        return schemeCode;
    }

    public void setSchemeCode(String schemeCode) {
        this.schemeCode = schemeCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getStateContribution() {
        return stateContribution;
    }

    public void setStateContribution(BigDecimal stateContribution) {
        this.stateContribution = stateContribution;
    }

    public BigDecimal getCentralContribution() {
        return centralContribution;
    }

    public void setCentralContribution(BigDecimal centralContribution) {
        this.centralContribution = centralContribution;
    }

    public String getDocumentUpload() {
        return documentUpload;
    }

    public void setDocumentUpload(String documentUpload) {
        this.documentUpload = documentUpload;
    }

    public String getRemarks1() {
        return remarks1;
    }

    public void setRemarks1(String remarks1) {
        this.remarks1 = remarks1;
    }
}
