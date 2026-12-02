
package com.glms.dto.scheme;

public class SchemeSearchRequest {

    private String schemeCode;
    private String schemeName;
    private String schemeMode;
    private String pfmsModelType;
    private String schemeType;
    private String status;

    private int page = 0;
    private int size = 10;

    public String getSchemeCode() {
        return schemeCode;
    }

    public void setSchemeCode(String schemeCode) {
        this.schemeCode = schemeCode;
    }

    public String getSchemeName() {
        return schemeName;
    }

    public void setSchemeName(String schemeName) {
        this.schemeName = schemeName;
    }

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}