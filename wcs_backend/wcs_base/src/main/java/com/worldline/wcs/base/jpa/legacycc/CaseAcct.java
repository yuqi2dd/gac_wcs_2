package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "CM_CASE_ACCT")
public class CaseAcct {

    @Id
    @Column(name = "ACCT_ENTITY_ID", length = 20)
    private String acctEntityId;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    public String getAcctEntityId() {
        return acctEntityId;
    }

    public void setAcctEntityId(String acctEntityId) {
        this.acctEntityId = acctEntityId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }
}
