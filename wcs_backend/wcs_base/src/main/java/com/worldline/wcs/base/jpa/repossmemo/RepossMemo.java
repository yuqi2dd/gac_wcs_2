package com.worldline.wcs.base.jpa.repossmemo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_REPOSS_MEMO")
public class RepossMemo {

    @Id
    @Column(name = "REPOSS_MEMO_ID", length = 32)
    private String repossMemoId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "REPOSS_MEMO", length = 1000)
    private String repossMemo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADD_TIME")
    private Date addTime;

    @Column(name = "OPERATOR", length = 20)
    private String operator;

    public String getRepossMemoId() {
        return repossMemoId;
    }

    public void setRepossMemoId(String repossMemoId) {
        this.repossMemoId = repossMemoId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getRepossMemo() {
        return repossMemo;
    }

    public void setRepossMemo(String repossMemo) {
        this.repossMemo = repossMemo;
    }

    public Date getAddTime() {
        return addTime;
    }

    public void setAddTime(Date addTime) {
        this.addTime = addTime;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }
}
