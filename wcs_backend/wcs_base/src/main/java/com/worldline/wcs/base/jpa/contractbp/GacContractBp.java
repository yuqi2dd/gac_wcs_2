package com.worldline.wcs.base.jpa.contractbp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(GacContractBpId.class)
@Table(name = "CONTRACT_BP")
public class GacContractBp {

    @Id
    @Column(name = "CONTRACT_ID", length = 20)
    private String contractId;

    @Id
    @Column(name = "BUSINESS_PARTNER_ID")
    private Long businessPartnerId;

    @Id
    @Column(name = "ROLE_CDE", length = 5)
    private String roleCde;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "CORRESPONDENCE_IND", length = 1)
    private String correspondenceInd;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Column(name = "BUSINESS_PARTNER_ID")
    private Long bpMain;

    @Column(name = "CONTRACT_ID")
    private Long contract;

    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public Long getBusinessPartnerId() {
        return businessPartnerId;
    }

    public void setBusinessPartnerId(Long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public String getRoleCde() {
        return roleCde;
    }

    public void setRoleCde(String roleCde) {
        this.roleCde = roleCde;
    }

    public Date getExecutionDte() {
        return executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public String getInsertedBy() {
        return insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public String getCorrespondenceInd() {
        return correspondenceInd;
    }

    public void setCorrespondenceInd(String correspondenceInd) {
        this.correspondenceInd = correspondenceInd;
    }

    public Date getEtlDate() {
        return etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Long getBpMain() {
        return bpMain;
    }

    public void setBpMain(Long bpMain) {
        this.bpMain = bpMain;
    }

    public Long getContract() {
        return contract;
    }

    public void setContract(Long contract) {
        this.contract = contract;
    }
}
