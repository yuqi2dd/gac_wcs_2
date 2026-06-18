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
@IdClass(GacBpOthrCnctPrsnId.class)
@Table(name = "BP_OTHR_CNCT_PRSN")
public class GacBpOthrCnctPrsn {

    @Id
    @Column(name = "BUSINESS_PARTNER_ID")
    private Long businessPartnerId;

    @Id
    @Column(name = "SEQ_ID")
    private Long seqId;

    @Column(name = "TITLE_ID")
    private Long titleId;

    @Column(name = "NAME_CH", length = 1210)
    private String nameCh;

    @Column(name = "MOBILE_NBR", length = 20)
    private String mobileNbr;

    @Column(name = "OFFICE_NBR", length = 20)
    private String officeNbr;

    @Column(name = "EMAIL_ADD", length = 50)
    private String emailAdd;

    @Column(name = "ADDRESS_1", length = 500)
    private String address1;

    @Column(name = "ADDRESS_2", length = 500)
    private String address2;

    @Column(name = "IDENTIFICATION_NBR", length = 60)
    private String identificationNbr;

    @Column(name = "IDENTIFICATION_TYPE_ID")
    private Long identificationTypeId;

    @Column(name = "NATIONALITY_ID")
    private Long nationalityId;

    @Temporal(TemporalType.DATE)
    @Column(name = "ESTABLISHED_DOB_DATE")
    private Date establishedDobDate;

    @Column(name = "ACTIVE_IND", length = 1)
    private String activeInd;

    @Column(name = "CSTM_1_ID")
    private Long cstm1Id;

    @Column(name = "DEFAULT_IND", length = 1)
    private String defaultInd;

    @Column(name = "STATUS_KEY", length = 30)
    private String statusKey;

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

    public Long getSeqId() {
        return seqId;
    }

    public void setSeqId(Long seqId) {
        this.seqId = seqId;
    }

    public Long getTitleId() {
        return titleId;
    }

    public void setTitleId(Long titleId) {
        this.titleId = titleId;
    }

    public String getNameCh() {
        return nameCh;
    }

    public void setNameCh(String nameCh) {
        this.nameCh = nameCh;
    }

    public String getMobileNbr() {
        return mobileNbr;
    }

    public void setMobileNbr(String mobileNbr) {
        this.mobileNbr = mobileNbr;
    }

    public String getOfficeNbr() {
        return officeNbr;
    }

    public void setOfficeNbr(String officeNbr) {
        this.officeNbr = officeNbr;
    }

    public String getEmailAdd() {
        return emailAdd;
    }

    public void setEmailAdd(String emailAdd) {
        this.emailAdd = emailAdd;
    }

    public String getAddress1() {
        return address1;
    }

    public void setAddress1(String address1) {
        this.address1 = address1;
    }

    public String getAddress2() {
        return address2;
    }

    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    public String getIdentificationNbr() {
        return identificationNbr;
    }

    public void setIdentificationNbr(String identificationNbr) {
        this.identificationNbr = identificationNbr;
    }

    public Long getIdentificationTypeId() {
        return identificationTypeId;
    }

    public void setIdentificationTypeId(Long identificationTypeId) {
        this.identificationTypeId = identificationTypeId;
    }

    public Long getNationalityId() {
        return nationalityId;
    }

    public void setNationalityId(Long nationalityId) {
        this.nationalityId = nationalityId;
    }

    public Date getEstablishedDobDate() {
        return establishedDobDate;
    }

    public void setEstablishedDobDate(Date establishedDobDate) {
        this.establishedDobDate = establishedDobDate;
    }

    public String getActiveInd() {
        return activeInd;
    }

    public void setActiveInd(String activeInd) {
        this.activeInd = activeInd;
    }

    public Long getCstm1Id() {
        return cstm1Id;
    }

    public void setCstm1Id(Long cstm1Id) {
        this.cstm1Id = cstm1Id;
    }

    public String getDefaultInd() {
        return defaultInd;
    }

    public void setDefaultInd(String defaultInd) {
        this.defaultInd = defaultInd;
    }

    public String getStatusKey() {
        return statusKey;
    }

    public void setStatusKey(String statusKey) {
        this.statusKey = statusKey;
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
