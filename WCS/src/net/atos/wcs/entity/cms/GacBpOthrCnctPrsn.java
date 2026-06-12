package net.atos.wcs.entity.cms;

import java.util.Date;

/**
 * BpOthrCnctPrsn entity. @author MyEclipse Persistence Tools
 */
public class GacBpOthrCnctPrsn implements java.io.Serializable {

    // Fields
    private long businessPartnerId;
    private long seqId;
    private Long titleId;
    private String nameCh;
    private String mobileNbr;
    private String officeNbr;
    private String emailAdd;
    private String address1;
    private String address2;
    private String identificationNbr;
    private Long identificationTypeId;
    private Long nationalityId;
    private Date establishedDobDate;
    private String activeInd;
    private Long cstm1Id;
    private String defaultInd;
    private String statusKey;
    private String sourceCode;
    private Date etlDate;

    // Constructors

    /** default constructor */
    public GacBpOthrCnctPrsn() {
    }

    /** minimal constructor */
    public GacBpOthrCnctPrsn(long businessPartnerId, long seqId) {
        this.businessPartnerId = businessPartnerId;
        this.seqId = seqId;
    }

    /** full constructor */
    public GacBpOthrCnctPrsn(long businessPartnerId, long seqId, Long titleId, String nameCh,
                              String mobileNbr, String officeNbr, String emailAdd, String address1,
                              String address2, String identificationNbr, Long identificationTypeId,
                              Long nationalityId, Date establishedDobDate, String activeInd, Long cstm1Id,
                              String defaultInd, String statusKey, String sourceCode, Date etlDate) {
        this.businessPartnerId = businessPartnerId;
        this.seqId = seqId;
        this.titleId = titleId;
        this.nameCh = nameCh;
        this.mobileNbr = mobileNbr;
        this.officeNbr = officeNbr;
        this.emailAdd = emailAdd;
        this.address1 = address1;
        this.address2 = address2;
        this.identificationNbr = identificationNbr;
        this.identificationTypeId = identificationTypeId;
        this.nationalityId = nationalityId;
        this.establishedDobDate = establishedDobDate;
        this.activeInd = activeInd;
        this.cstm1Id = cstm1Id;
        this.defaultInd = defaultInd;
        this.statusKey = statusKey;
        this.sourceCode = sourceCode;
        this.etlDate = etlDate;
    }

    // Property accessors

    public long getBusinessPartnerId() {
        return this.businessPartnerId;
    }

    public void setBusinessPartnerId(long businessPartnerId) {
        this.businessPartnerId = businessPartnerId;
    }

    public long getSeqId() {
        return this.seqId;
    }

    public void setSeqId(long seqId) {
        this.seqId = seqId;
    }

    public Long getTitleId() {
        return this.titleId;
    }

    public void setTitleId(Long titleId) {
        this.titleId = titleId;
    }

    public String getNameCh() {
        return this.nameCh;
    }

    public void setNameCh(String nameCh) {
        this.nameCh = nameCh;
    }

    public String getMobileNbr() {
        return this.mobileNbr;
    }

    public void setMobileNbr(String mobileNbr) {
        this.mobileNbr = mobileNbr;
    }

    public String getOfficeNbr() {
        return this.officeNbr;
    }

    public void setOfficeNbr(String officeNbr) {
        this.officeNbr = officeNbr;
    }

    public String getEmailAdd() {
        return this.emailAdd;
    }

    public void setEmailAdd(String emailAdd) {
        this.emailAdd = emailAdd;
    }

    public String getAddress1() {
        return this.address1;
    }

    public void setAddress1(String address1) {
        this.address1 = address1;
    }

    public String getAddress2() {
        return this.address2;
    }

    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    public String getIdentificationNbr() {
        return this.identificationNbr;
    }

    public void setIdentificationNbr(String identificationNbr) {
        this.identificationNbr = identificationNbr;
    }

    public Long getIdentificationTypeId() {
        return this.identificationTypeId;
    }

    public void setIdentificationTypeId(Long identificationTypeId) {
        this.identificationTypeId = identificationTypeId;
    }

    public Long getNationalityId() {
        return this.nationalityId;
    }

    public void setNationalityId(Long nationalityId) {
        this.nationalityId = nationalityId;
    }

    public Date getEstablishedDobDate() {
        return this.establishedDobDate;
    }

    public void setEstablishedDobDate(Date establishedDobDate) {
        this.establishedDobDate = establishedDobDate;
    }

    public String getActiveInd() {
        return this.activeInd;
    }

    public void setActiveInd(String activeInd) {
        this.activeInd = activeInd;
    }

    public Long getCstm1Id() {
        return this.cstm1Id;
    }

    public void setCstm1Id(Long cstm1Id) {
        this.cstm1Id = cstm1Id;
    }

    public String getDefaultInd() {
        return this.defaultInd;
    }

    public void setDefaultInd(String defaultInd) {
        this.defaultInd = defaultInd;
    }

    public String getStatusKey() {
        return this.statusKey;
    }

    public void setStatusKey(String statusKey) {
        this.statusKey = statusKey;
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
        if (!(other instanceof GacBpOthrCnctPrsn)) return false;
        GacBpOthrCnctPrsn castOther = (GacBpOthrCnctPrsn) other;

        return (this.getBusinessPartnerId() == castOther.getBusinessPartnerId()) &&
               (this.getSeqId() == castOther.getSeqId());
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 37 * result + (int) this.getBusinessPartnerId();
        result = 37 * result + (int) this.getSeqId();
        return result;
    }

    @Override
    public String toString() {
        return "GacBpOthrCnctPrsn{" +
                "businessPartnerId=" + businessPartnerId +
                ", seqId=" + seqId +
                ", titleId=" + titleId +
                ", nameCh='" + nameCh + '\'' +
                ", mobileNbr='" + mobileNbr + '\'' +
                ", officeNbr='" + officeNbr + '\'' +
                ", emailAdd='" + emailAdd + '\'' +
                ", address1='" + address1 + '\'' +
                ", address2='" + address2 + '\'' +
                ", identificationNbr='" + identificationNbr + '\'' +
                ", identificationTypeId=" + identificationTypeId +
                ", nationalityId=" + nationalityId +
                ", establishedDobDate=" + establishedDobDate +
                ", activeInd='" + activeInd + '\'' +
                ", cstm1Id=" + cstm1Id +
                ", defaultInd='" + defaultInd + '\'' +
                ", statusKey='" + statusKey + '\'' +
                ", sourceCode='" + sourceCode + '\'' +
                ", etlDate=" + etlDate +
                '}';
    }
}
