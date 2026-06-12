package com.worldline.wcs.web.bizparameters.casetype.dto;

public class CaseTypeSaveRequest {

    private String caseTypeId;
    private String caseTypeNameCn;
    private String caseTypeNameEn;

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getCaseTypeNameCn() {
        return caseTypeNameCn;
    }

    public void setCaseTypeNameCn(String caseTypeNameCn) {
        this.caseTypeNameCn = caseTypeNameCn;
    }

    public String getCaseTypeNameEn() {
        return caseTypeNameEn;
    }

    public void setCaseTypeNameEn(String caseTypeNameEn) {
        this.caseTypeNameEn = caseTypeNameEn;
    }
}
