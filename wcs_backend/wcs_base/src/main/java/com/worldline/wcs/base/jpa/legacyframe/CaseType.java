package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CT_CASE_TYPE")
public class CaseType {

    @Id
    @Column(name = "CASE_TYPE_ID", length = 4)
    private String caseTypeId;

    @Column(name = "CASE_TYPE_NAME", nullable = false, length = 60)
    private String caseTypeName;

    @Column(name = "CASE_TYPE_DESC", length = 90)
    private String caseTypeDesc;

    public String getCaseTypeId() {
        return caseTypeId;
    }

    public void setCaseTypeId(String caseTypeId) {
        this.caseTypeId = caseTypeId;
    }

    public String getCaseTypeName() {
        return caseTypeName;
    }

    public void setCaseTypeName(String caseTypeName) {
        this.caseTypeName = caseTypeName;
    }

    public String getCaseTypeDesc() {
        return caseTypeDesc;
    }

    public void setCaseTypeDesc(String caseTypeDesc) {
        this.caseTypeDesc = caseTypeDesc;
    }
}
