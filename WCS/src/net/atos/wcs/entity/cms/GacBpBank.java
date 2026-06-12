package net.atos.wcs.entity.cms;

import java.math.BigDecimal;
import java.util.Date;

/**
 * BpBank entity. @author MyEclipse Persistence Tools
 */
public class GacBpBank implements java.io.Serializable {

    // Fields
    private long businessPartnerId;
    private long accountSeq;
    private Long bpPrimaryId;
    private Long bpSecondaryId;
    private String accountNme;
    private String relationshipCde;
    private String accountTypeCde;
    private String accountNbr;
    private String defaultInd;
    private Date executionDte;
    private Long bpBeneficiaryId;
    private String insertedBy;
    private String roleCde;
    private String accountFreezeInd;
    private String chequeSplitInd;
    private String accountCde;
    private String externalContractNbr;
    private String bpAgreementNbr;
    private String transactionTyp;
    private String transactionMde;
    private String batchExpressInd;
    private String accountNmeMlg;
    private String sourceCode;
    private Date etlDate;

    // Constructors

    /** default constructor */
    public GacBpBank() {
    }

    /** minimal constructor */
    public GacBpBank(long businessPartnerId, long accountSeq) {
        this.businessPartnerId = businessPartnerId;
        this.accountSeq = accountSeq;
    }

    // Property accessors

    public long getBusinessPartnerId() {
        return this.businessPartnerId;
    }

    public void setBusinessPartnerId(long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public long getAccountSeq() {
        return this.accountSeq;
    }

    public void setAccountSeq(long accountSeq) {
        this.accountSeq = accountSeq;
    }

    public Long getBpPrimaryId() {
        return this.bpPrimaryId;
    }

    public void setBpPrimaryId(Long bpPrimaryId) {
        this.bpPrimaryId = bpPrimaryId;
    }

    public Long getBpSecondaryId() {
        return this.bpSecondaryId;
    }

    public void setBpSecondaryId(Long bpSecondaryId) {
        this.bpSecondaryId = bpSecondaryId;
    }

    public String getAccountNme() {
        return this.accountNme;
    }

    public void setAccountNme(String accountNme) {
        this.accountNme = accountNme;
    }

    public String getRelationshipCde() {
        return this.relationshipCde;
    }

    public void setRelationshipCde(String relationshipCde) {
        this.relationshipCde = relationshipCde;
    }

    public String getAccountTypeCde() {
        return this.accountTypeCde;
    }

    public void setAccountTypeCde(String accountTypeCde) {
        this.accountTypeCde = accountTypeCde;
    }

    public String getAccountNbr() {
        return this.accountNbr;
    }

    public void setAccountNbr(String accountNbr) {
        this.accountNbr = accountNbr;
    }

    public String getDefaultInd() {
        return this.defaultInd;
    }

    public void setDefaultInd(String defaultInd) {
        this.defaultInd = defaultInd;
    }

    public Date getExecutionDte() {
        return this.executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public Long getBpBeneficiaryId() {
        return this.bpBeneficiaryId;
    }

    public void setBpBeneficiaryId(Long bpBeneficiaryId) {
        this.bpBeneficiaryId = bpBeneficiaryId;
    }

    public String getInsertedBy() {
        return this.insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public String getRoleCde() {
        return this.roleCde;
    }

    public void setRoleCde(String roleCde) {
        this.roleCde = roleCde;
    }

    public String getAccountFreezeInd() {
        return this.accountFreezeInd;
    }

    public void setAccountFreezeInd(String accountFreezeInd) {
        this.accountFreezeInd = accountFreezeInd;
    }

    public String getChequeSplitInd() {
        return this.chequeSplitInd;
    }

    public void setChequeSplitInd(String chequeSplitInd) {
        this.chequeSplitInd = chequeSplitInd;
    }

    public String getAccountCde() {
        return this.accountCde;
    }

    public void setAccountCde(String accountCde) {
        this.accountCde = accountCde;
    }

    public String getExternalContractNbr() {
        return this.externalContractNbr;
    }

    public void setExternalContractNbr(String externalContractNbr) {
        this.externalContractNbr = externalContractNbr;
    }

    public String getBpAgreementNbr() {
        return this.bpAgreementNbr;
    }

    public void setBpAgreementNbr(String bpAgreementNbr) {
        this.bpAgreementNbr = bpAgreementNbr;
    }

    public String getTransactionTyp() {
        return this.transactionTyp;
    }

    public void setTransactionTyp(String transactionTyp) {
        this.transactionTyp = transactionTyp;
    }

    public String getTransactionMde() {
        return this.transactionMde;
    }

    public void setTransactionMde(String transactionMde) {
        this.transactionMde = transactionMde;
    }

    public String getBatchExpressInd() {
        return this.batchExpressInd;
    }

    public void setBatchExpressInd(String batchExpressInd) {
        this.batchExpressInd = batchExpressInd;
    }

    public String getAccountNmeMlg() {
        return this.accountNmeMlg;
    }

    public void setAccountNmeMlg(String accountNmeMlg) {
        this.accountNmeMlg = accountNmeMlg;
    }

    public String getSourceCode() {
        return this.sourceCode;
    }

    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    public Date getEtlDate() {
        return this.etlDate;
    }

    public void setEtlDate(Date etlDate) {
        this.etlDate = etlDate;
    }

    @Override
    public boolean equals(Object other) {
        if ((this == other)) return true;
        if ((other == null)) return false;
        if (!(other instanceof GacBpBank)) return false;
        GacBpBank castOther = (GacBpBank) other;
        
        return (this.getBusinessPartnerId() == castOther.getBusinessPartnerId()) &&
               (this.getAccountSeq() == castOther.getAccountSeq());
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + (int) this.getBusinessPartnerId();
        result = 37 * result + (int) this.getAccountSeq();
        return result;
    }

    @Override
    public String toString() {
        return "GacBpBank{" +
                "businessPartnerId=" + businessPartnerId +
                ", accountSeq=" + accountSeq +
                ", accountNme='" + accountNme + '\'' +
                ", accountNbr='" + accountNbr + '\'' +
                ", accountTypeCde='" + accountTypeCde + '\'' +
                ", sourceCode='" + sourceCode + '\'' +
                '}';
    }
}
