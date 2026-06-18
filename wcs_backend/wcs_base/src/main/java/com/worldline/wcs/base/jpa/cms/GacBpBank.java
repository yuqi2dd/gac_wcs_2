package com.worldline.wcs.base.jpa.cms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(GacBpBankId.class)
@Table(name = "BP_BANK")
public class GacBpBank {

    @Id
    @Column(name = "BUSINESS_PARTNER_ID")
    private Long businessPartnerId;

    @Id
    @Column(name = "ACCOUNT_SEQ")
    private Long accountSeq;

    @Column(name = "BP_PRIMARY_ID")
    private Long bpPrimaryId;

    @Column(name = "BP_SECONDARY_ID")
    private Long bpSecondaryId;

    @Column(name = "ACCOUNT_NME", length = 255)
    private String accountNme;

    @Column(name = "RELATIONSHIP_CDE", length = 5)
    private String relationshipCde;

    @Column(name = "ACCOUNT_TYPE_CDE", length = 5)
    private String accountTypeCde;

    @Column(name = "ACCOUNT_NBR", length = 50)
    private String accountNbr;

    @Column(name = "DEFAULT_IND", length = 1)
    private String defaultInd;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "BP_BENEFICIARY_ID")
    private Long bpBeneficiaryId;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "ROLE_CDE", length = 5)
    private String roleCde;

    @Column(name = "ACCOUNT_FREEZE_IND", length = 1)
    private String accountFreezeInd;

    @Column(name = "CHEQUE_SPLIT_IND", length = 1)
    private String chequeSplitInd;

    @Column(name = "ACCOUNT_CDE", length = 20)
    private String accountCde;

    @Column(name = "EXTERNAL_CONTRACT_NBR", length = 20)
    private String externalContractNbr;

    @Column(name = "BP_AGREEMENT_NBR", length = 20)
    private String bpAgreementNbr;

    @Column(name = "TRANSACTION_TYP", length = 3)
    private String transactionTyp;

    @Column(name = "TRANSACTION_MDE", length = 3)
    private String transactionMde;

    @Column(name = "BATCH_EXPRESS_IND", length = 1)
    private String batchExpressInd;

    @Column(name = "ACCOUNT_NME_MLG", length = 510)
    private String accountNmeMlg;

    @Column(name = "SOURCE_CODE", length = 20)
    private String sourceCode;

    @Temporal(TemporalType.DATE)
    @Column(name = "ETL_DATE")
    private Date etlDate;

    public Long getBusinessPartnerId() {
        return businessPartnerId;
    }

    public void setBusinessPartnerId(Long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public Long getAccountSeq() {
        return accountSeq;
    }

    public void setAccountSeq(Long accountSeq) {
        this.accountSeq = accountSeq;
    }

    public Long getBpPrimaryId() {
        return bpPrimaryId;
    }

    public void setBpPrimaryId(Long bpPrimaryId) {
        this.bpPrimaryId = bpPrimaryId;
    }

    public Long getBpSecondaryId() {
        return bpSecondaryId;
    }

    public void setBpSecondaryId(Long bpSecondaryId) {
        this.bpSecondaryId = bpSecondaryId;
    }

    public String getAccountNme() {
        return accountNme;
    }

    public void setAccountNme(String accountNme) {
        this.accountNme = accountNme;
    }

    public String getRelationshipCde() {
        return relationshipCde;
    }

    public void setRelationshipCde(String relationshipCde) {
        this.relationshipCde = relationshipCde;
    }

    public String getAccountTypeCde() {
        return accountTypeCde;
    }

    public void setAccountTypeCde(String accountTypeCde) {
        this.accountTypeCde = accountTypeCde;
    }

    public String getAccountNbr() {
        return accountNbr;
    }

    public void setAccountNbr(String accountNbr) {
        this.accountNbr = accountNbr;
    }

    public String getDefaultInd() {
        return defaultInd;
    }

    public void setDefaultInd(String defaultInd) {
        this.defaultInd = defaultInd;
    }

    public Date getExecutionDte() {
        return executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public Long getBpBeneficiaryId() {
        return bpBeneficiaryId;
    }

    public void setBpBeneficiaryId(Long bpBeneficiaryId) {
        this.bpBeneficiaryId = bpBeneficiaryId;
    }

    public String getInsertedBy() {
        return insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public String getRoleCde() {
        return roleCde;
    }

    public void setRoleCde(String roleCde) {
        this.roleCde = roleCde;
    }

    public String getAccountFreezeInd() {
        return accountFreezeInd;
    }

    public void setAccountFreezeInd(String accountFreezeInd) {
        this.accountFreezeInd = accountFreezeInd;
    }

    public String getChequeSplitInd() {
        return chequeSplitInd;
    }

    public void setChequeSplitInd(String chequeSplitInd) {
        this.chequeSplitInd = chequeSplitInd;
    }

    public String getAccountCde() {
        return accountCde;
    }

    public void setAccountCde(String accountCde) {
        this.accountCde = accountCde;
    }

    public String getExternalContractNbr() {
        return externalContractNbr;
    }

    public void setExternalContractNbr(String externalContractNbr) {
        this.externalContractNbr = externalContractNbr;
    }

    public String getBpAgreementNbr() {
        return bpAgreementNbr;
    }

    public void setBpAgreementNbr(String bpAgreementNbr) {
        this.bpAgreementNbr = bpAgreementNbr;
    }

    public String getTransactionTyp() {
        return transactionTyp;
    }

    public void setTransactionTyp(String transactionTyp) {
        this.transactionTyp = transactionTyp;
    }

    public String getTransactionMde() {
        return transactionMde;
    }

    public void setTransactionMde(String transactionMde) {
        this.transactionMde = transactionMde;
    }

    public String getBatchExpressInd() {
        return batchExpressInd;
    }

    public void setBatchExpressInd(String batchExpressInd) {
        this.batchExpressInd = batchExpressInd;
    }

    public String getAccountNmeMlg() {
        return accountNmeMlg;
    }

    public void setAccountNmeMlg(String accountNmeMlg) {
        this.accountNmeMlg = accountNmeMlg;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }
}
