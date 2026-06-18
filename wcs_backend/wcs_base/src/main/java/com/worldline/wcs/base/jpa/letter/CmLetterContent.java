package com.worldline.wcs.base.jpa.letter;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_LETTER_CONTENT")
public class CmLetterContent {

    @Id
    @Column(name = "SEQ", length = 32)
    private String seq;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO", length = 20)
    private String contractNo;

    @Column(name = "POSTAL_CODE", length = 10)
    private String postalCode;

    @Column(name = "COUNTRY", length = 20)
    private String country;

    @Column(name = "PROVINCE", length = 50)
    private String province;

    @Column(name = "CITY", length = 50)
    private String city;

    @Column(name = "ADDRESS")
    private String address;

    @Column(name = "RECEIVER_NAME")
    private String receiverName;

    @Column(name = "RECEIVER_TITLE", length = 50)
    private String receiverTitle;

    @Column(name = "BORROWER_NAME")
    private String borrowerName;

    @Column(name = "BORROWER_TITLE", length = 50)
    private String borrowerTitle;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "OD_DUE_DATE")
    private Date odDueDate;

@Column(name = "TOTAL_OD_AMT")
    private Double totalOdAmt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_DEDUCT_DAY")
    private Date lastDeductDay;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DATELINE")
    private Date dateline;

    @Column(name = "INTERNAL_BARCODE", length = 50)
    private String internalBarcode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATE_DATE")
    private Date createDate;

    @Column(name = "USER_ID")
    private String userId;

    public String getSeq() {
        return seq;
    }

    public void setSeq(String seq) {
        this.seq = seq;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverTitle() {
        return receiverTitle;
    }

    public void setReceiverTitle(String receiverTitle) {
        this.receiverTitle = receiverTitle;
    }

    public String getBorrowerName() {
        return borrowerName;
    }

    public void setBorrowerName(String borrowerName) {
        this.borrowerName = borrowerName;
    }

    public String getBorrowerTitle() {
        return borrowerTitle;
    }

    public void setBorrowerTitle(String borrowerTitle) {
        this.borrowerTitle = borrowerTitle;
    }

    public Date getOdDueDate() {
        return odDueDate;
    }

    public void setOdDueDate(Date odDueDate) {
        this.odDueDate = odDueDate;
    }

    public Double getTotalOdAmt() {
        return totalOdAmt;
    }

    public void setTotalOdAmt(Double totalOdAmt) {
        this.totalOdAmt = totalOdAmt;
    }

    public Date getLastDeductDay() {
        return lastDeductDay;
    }

    public void setLastDeductDay(Date lastDeductDay) {
        this.lastDeductDay = lastDeductDay;
    }

    public Date getDateline() {
        return dateline;
    }

    public void setDateline(Date dateline) {
        this.dateline = dateline;
    }

    public String getInternalBarcode() {
        return internalBarcode;
    }

    public void setInternalBarcode(String internalBarcode) {
        this.internalBarcode = internalBarcode;
    }

    public Date getCreateDate() {
        return createDate;
    }

    public void setCreateDate(Date createDate) {
        this.createDate = createDate;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
