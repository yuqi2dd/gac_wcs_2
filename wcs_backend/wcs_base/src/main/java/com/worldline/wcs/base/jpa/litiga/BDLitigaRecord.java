package com.worldline.wcs.base.jpa.litiga;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_LITIGA_RECORD")
public class BDLitigaRecord {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_ID", length = 10)
    private String contractId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DATE")
    private Date createDate;

    @Column(name = "USER_ID", length = 255)
    private String userId;

    @Column(name = "LIT_FLAG", length = 2)
    private String litFlag;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getLitFlag() {
        return litFlag;
    }

    public void setLitFlag(String litFlag) {
        this.litFlag = litFlag;
    }
}
