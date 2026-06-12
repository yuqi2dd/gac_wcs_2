package com.worldline.wcs.web.bizparameters.taskcategory.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TH_CASE_TYPE")
public class TaskCaseType {

    @Id
    @Column(name = "CASE_TYPE_ID", nullable = false, length = 4)
    private String caseTypeId;

    @Column(name = "CASE_TYPE_NAME_CN")
    private String caseTypeNameCn;

    @Column(name = "CASE_TYPE_NAME_EN")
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
