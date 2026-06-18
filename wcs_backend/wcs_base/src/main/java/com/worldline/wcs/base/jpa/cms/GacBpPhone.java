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
@IdClass(GacBpPhoneId.class)
@Table(name = "BP_PHONE")
public class GacBpPhone {

    @Id
    @Column(name = "PHONE_SEQ")
    private Integer phoneSeq;

    @Id
    @Column(name = "BUSINESS_PARTNER_ID")
    private Long bpMain;

    @Column(name = "COUNTRY_CDE", length = 5)
    private String countryCde;

    @Column(name = "PHONE_TYPE_CDE", length = 5)
    private String phoneTypeCde;

    @Column(name = "PHONE_NBR", length = 30)
    private String phoneNbr;

    @Column(name = "AREA_CDE", length = 20)
    private String areaCde;

    @Column(name = "ADDRESS_SEQ")
    private Integer addressSeq;

    @Column(name = "EXTENSION_NBR", length = 20)
    private String extensionNbr;

    @Temporal(TemporalType.DATE)
    @Column(name = "EXECUTION_DTE")
    private Date executionDte;

    @Column(name = "INSERTED_BY", length = 20)
    private String insertedBy;

    @Column(name = "APPLICATION_REPORT_IND", length = 1)
    private String applicationReportInd;

    @Column(name = "SETTLEMENT_AUTHORITY_IND", length = 1)
    private String settlementAuthorityInd;

    public Integer getPhoneSeq() {
        return phoneSeq;
    }

    public void setPhoneSeq(Integer phoneSeq) {
        this.phoneSeq = phoneSeq;
    }

    public Long getBpMain() {
        return bpMain;
    }

    public void setBpMain(Long bpMain) {
        this.bpMain = bpMain;
    }

    public String getCountryCde() {
        return countryCde;
    }

    public void setCountryCde(String countryCde) {
        this.countryCde = countryCde;
    }

    public String getPhoneTypeCde() {
        return phoneTypeCde;
    }

    public void setPhoneTypeCde(String phoneTypeCde) {
        this.phoneTypeCde = phoneTypeCde;
    }

    public String getPhoneNbr() {
        return phoneNbr;
    }

    public void setPhoneNbr(String phoneNbr) {
        this.phoneNbr = phoneNbr;
    }

    public String getAreaCde() {
        return areaCde;
    }

    public void setAreaCde(String areaCde) {
        this.areaCde = areaCde;
    }

    public Integer getAddressSeq() {
        return addressSeq;
    }

    public void setAddressSeq(Integer addressSeq) {
        this.addressSeq = addressSeq;
    }

    public String getExtensionNbr() {
        return extensionNbr;
    }

    public void setExtensionNbr(String extensionNbr) {
        this.extensionNbr = extensionNbr;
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

    public String getApplicationReportInd() {
        return applicationReportInd;
    }

    public void setApplicationReportInd(String applicationReportInd) {
        this.applicationReportInd = applicationReportInd;
    }

    public String getSettlementAuthorityInd() {
        return settlementAuthorityInd;
    }

    public void setSettlementAuthorityInd(String settlementAuthorityInd) {
        this.settlementAuthorityInd = settlementAuthorityInd;
    }
}
