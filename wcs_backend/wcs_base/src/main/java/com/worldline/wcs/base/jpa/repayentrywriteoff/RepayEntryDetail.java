package com.worldline.wcs.base.jpa.repayentrywriteoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_REPAY_ENTRY_DETAIL")
public class RepayEntryDetail {

    @Id
    @Column(name = "ID", length = 42)
    private String id;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

@Column(name = "REPAYMENT_AMT")
    private Double repaymentAmt;

    @Column(name = "REPAYMENT_TYPE", length = 30)
    private String repaymentType;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_TIME")
    private Date createTime;

    @Column(name = "ENTRY_ID", length = 32)
    private String entryId;

    @Column(name = "MEMO", length = 2400)
    private String memo;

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

    public Double getRepaymentAmt() {
        return repaymentAmt;
    }

    public void setRepaymentAmt(Double repaymentAmt) {
        this.repaymentAmt = repaymentAmt;
    }

    public String getRepaymentType() {
        return repaymentType;
    }

    public void setRepaymentType(String repaymentType) {
        this.repaymentType = repaymentType;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getEntryId() {
        return entryId;
    }

    public void setEntryId(String entryId) {
        this.entryId = entryId;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
