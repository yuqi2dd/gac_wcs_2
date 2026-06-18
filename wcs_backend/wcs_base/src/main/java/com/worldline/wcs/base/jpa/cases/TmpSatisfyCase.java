package com.worldline.wcs.base.jpa.cases;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "TMP_SATISFY_CASE")
public class TmpSatisfyCase {

    @Id
    @Column(name = "CASE_ID", length = 40)
    private String caseId;

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }
}
