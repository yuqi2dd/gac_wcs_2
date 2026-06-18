package com.worldline.wcs.base.jpa.gl;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "GL_VIEW")
public class GlView {

    @Id
    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "EXTERNAL_CONTRACT_NBR", length = 20)
    private String externalContractNbr;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CONTRACT_START_DTE")
    private Date contractStartDte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CONTRACT_END_DTE")
    private Date contractEndDte;

    @Column(name = "FINANCIAL_PRODUCT_ID")
    private Long financialProductId;

    @Column(name = "ASSET_CONDITION_CDE", length = 5)
    private String assetConditionCde;

    @Column(name = "CONTRACT_TRM")
    private Integer contractTrm;

    @Column(name = "ASSET_BRAND_CDE", length = 5)
    private String assetBrandCde;

    @Column(name = "LOAN_CLASSIFICATION_CDE", length = 5)
    private String loanClassificationCde;

    @Column(name = "PMS_DEALER_NBR", length = 20)
    private String pmsDealerNbr;

    @Column(name = "DD_ACCOUNT_NBR", length = 20)
    private String ddAccountNbr;

    @Column(name = "GSAFC_ACCOUNT_NBR", length = 20)
    private String gsafcAccountNbr;

    @Column(name = "REPOSS_STATUS", length = 1)
    private String repossStatus;

    @Column(name = "JL_FLAG", length = 1)
    private String jlFlag;

    @Column(name = "JNT_FINC_SHRG_PCNT", precision = 8, scale = 5)
    private BigDecimal jntFincShrgPcnt;

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getExternalContractNbr() {
        return externalContractNbr;
    }

    public void setExternalContractNbr(String externalContractNbr) {
        this.externalContractNbr = externalContractNbr;
    }

    public Date getContractStartDte() {
        return contractStartDte;
    }

    public void setContractStartDte(Date contractStartDte) {
        this.contractStartDte = contractStartDte;
    }

    public Date getContractEndDte() {
        return contractEndDte;
    }

    public void setContractEndDte(Date contractEndDte) {
        this.contractEndDte = contractEndDte;
    }

    public Long getFinancialProductId() {
        return financialProductId;
    }

    public void setFinancialProductId(Long financialProductId) {
        this.financialProductId = financialProductId;
    }

    public String getAssetConditionCde() {
        return assetConditionCde;
    }

    public void setAssetConditionCde(String assetConditionCde) {
        this.assetConditionCde = assetConditionCde;
    }

    public Integer getContractTrm() {
        return contractTrm;
    }

    public void setContractTrm(Integer contractTrm) {
        this.contractTrm = contractTrm;
    }

    public String getAssetBrandCde() {
        return assetBrandCde;
    }

    public void setAssetBrandCde(String assetBrandCde) {
        this.assetBrandCde = assetBrandCde;
    }

    public String getLoanClassificationCde() {
        return loanClassificationCde;
    }

    public void setLoanClassificationCde(String loanClassificationCde) {
        this.loanClassificationCde = loanClassificationCde;
    }

    public String getPmsDealerNbr() {
        return pmsDealerNbr;
    }

    public void setPmsDealerNbr(String pmsDealerNbr) {
        this.pmsDealerNbr = pmsDealerNbr;
    }

    public String getDdAccountNbr() {
        return ddAccountNbr;
    }

    public void setDdAccountNbr(String ddAccountNbr) {
        this.ddAccountNbr = ddAccountNbr;
    }

    public String getGsafcAccountNbr() {
        return gsafcAccountNbr;
    }

    public void setGsafcAccountNbr(String gsafcAccountNbr) {
        this.gsafcAccountNbr = gsafcAccountNbr;
    }

    public String getRepossStatus() {
        return repossStatus;
    }

    public void setRepossStatus(String repossStatus) {
        this.repossStatus = repossStatus;
    }

    public String getJlFlag() {
        return jlFlag;
    }

    public void setJlFlag(String jlFlag) {
        this.jlFlag = jlFlag;
    }

    public BigDecimal getJntFincShrgPcnt() {
        return jntFincShrgPcnt;
    }

    public void setJntFincShrgPcnt(BigDecimal jntFincShrgPcnt) {
        this.jntFincShrgPcnt = jntFincShrgPcnt;
    }
}
