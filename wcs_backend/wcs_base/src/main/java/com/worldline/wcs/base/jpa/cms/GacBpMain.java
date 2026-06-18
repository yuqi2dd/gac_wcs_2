package com.worldline.wcs.base.jpa.cms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BP_MAIN")
public class GacBpMain {

    @Id
    @Column(name = "BUSINESS_PARTNER_ID")
    private Long businessPartnerId;

    @Column(name = "MARKETING_MATERIAL_IND", length = 1)
    private String marketingMaterialInd;

    @Column(name = "LEGAL_STATUS_CDE", length = 5)
    private String legalStatusCde;

    @Column(name = "SHARE_INFORMATION_IND", length = 1)
    private String shareInformationInd;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "BUSINESS_PARTNER_NME")
    private String businessPartnerNme;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "BUSINESS_PARTNER_NBR", length = 20)
    private String businessPartnerNbr;

    @Column(name = "SUED_IND", length = 1)
    private String suedInd;

    @Column(name = "EXPOSURE_IND", length = 1)
    private String exposureInd;

    @Column(name = "COLLECTION_LETTER_IND", length = 1)
    private String collectionLetterInd;

    @Column(name = "PMS_DEALER_NBR", length = 20)
    private String pmsDealerNbr;

    @Column(name = "TRADE_NME")
    private String tradeNme;

    @Column(name = "DEFAULT_IND", length = 1)
    private String defaultInd;

    @Column(name = "CUSTOMER_TYP", length = 5)
    private String customerTyp;

    @Column(name = "BUSINESS_PARTNER_NME_MLG", length = 510)
    private String businessPartnerNmeMlg;

    @Column(name = "BP_COFC_CDE", length = 10)
    private String bpCofcCde;

    @Column(name = "APPLICATION_RUNNING_NBR")
    private Long applicationRunningNbr;

    @Column(name = "DD_REF_NBR")
    private Long ddRefNbr;

    public Long getBusinessPartnerId() {
        return businessPartnerId;
    }

    public void setBusinessPartnerId(Long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public String getMarketingMaterialInd() {
        return marketingMaterialInd;
    }

    public void setMarketingMaterialInd(String marketingMaterialInd) {
        this.marketingMaterialInd = marketingMaterialInd;
    }

    public String getLegalStatusCde() {
        return legalStatusCde;
    }

    public void setLegalStatusCde(String legalStatusCde) {
        this.legalStatusCde = legalStatusCde;
    }

    public String getShareInformationInd() {
        return shareInformationInd;
    }

    public void setShareInformationInd(String shareInformationInd) {
        this.shareInformationInd = shareInformationInd;
    }

    public String getInsertedBy() {
        return insertedBy;
    }

    public void setInsertedBy(String insertedBy) {
        this.insertedBy = insertedBy;
    }

    public String getBusinessPartnerNme() {
        return businessPartnerNme;
    }

    public void setBusinessPartnerNme(String businessPartnerNme) {
        this.businessPartnerNme = businessPartnerNme;
    }

    public Date getExecutionDte() {
        return executionDte;
    }

    public void setExecutionDte(Date executionDte) {
        this.executionDte = executionDte;
    }

    public String getBusinessPartnerNbr() {
        return businessPartnerNbr;
    }

    public void setBusinessPartnerNbr(String businessPartnerNbr) {
        this.businessPartnerNbr = businessPartnerNbr;
    }

    public String getSuedInd() {
        return suedInd;
    }

    public void setSuedInd(String suedInd) {
        this.suedInd = suedInd;
    }

    public String getExposureInd() {
        return exposureInd;
    }

    public void setExposureInd(String exposureInd) {
        this.exposureInd = exposureInd;
    }

    public String getCollectionLetterInd() {
        return collectionLetterInd;
    }

    public void setCollectionLetterInd(String collectionLetterInd) {
        this.collectionLetterInd = collectionLetterInd;
    }

    public String getPmsDealerNbr() {
        return pmsDealerNbr;
    }

    public void setPmsDealerNbr(String pmsDealerNbr) {
        this.pmsDealerNbr = pmsDealerNbr;
    }

    public String getTradeNme() {
        return tradeNme;
    }

    public void setTradeNme(String tradeNme) {
        this.tradeNme = tradeNme;
    }

    public String getDefaultInd() {
        return defaultInd;
    }

    public void setDefaultInd(String defaultInd) {
        this.defaultInd = defaultInd;
    }

    public String getCustomerTyp() {
        return customerTyp;
    }

    public void setCustomerTyp(String customerTyp) {
        this.customerTyp = customerTyp;
    }

    public String getBusinessPartnerNmeMlg() {
        return businessPartnerNmeMlg;
    }

    public void setBusinessPartnerNmeMlg(String businessPartnerNmeMlg) {
        this.businessPartnerNmeMlg = businessPartnerNmeMlg;
    }

    public String getBpCofcCde() {
        return bpCofcCde;
    }

    public void setBpCofcCde(String bpCofcCde) {
        this.bpCofcCde = bpCofcCde;
    }

    public Long getApplicationRunningNbr() {
        return applicationRunningNbr;
    }

    public void setApplicationRunningNbr(Long applicationRunningNbr) {
        this.applicationRunningNbr = applicationRunningNbr;
    }

    public Long getDdRefNbr() {
        return ddRefNbr;
    }

    public void setDdRefNbr(Long ddRefNbr) {
        this.ddRefNbr = ddRefNbr;
    }
}
