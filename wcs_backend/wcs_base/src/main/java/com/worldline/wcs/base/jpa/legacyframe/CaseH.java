package com.worldline.wcs.base.jpa.legacyframe;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_CASE_H")
public class CaseH {

    @Id
    @Column(name = "CASE_H_ID", length = 10)
    private String caseHId;

    public String getCaseHId() {
        return caseHId;
    }

    public void setCaseHId(String caseHId) {
        this.caseHId = caseHId;
    }
}
