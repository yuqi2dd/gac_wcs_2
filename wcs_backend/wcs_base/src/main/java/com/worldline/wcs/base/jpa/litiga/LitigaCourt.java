package com.worldline.wcs.base.jpa.litiga;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PM_LITIGA_COURT")
public class LitigaCourt {

    @Id
    @Column(name = "COURT_ID")
    private String courtId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "COURT_NAME", nullable = false)
    private String courtName;

    @Column(name = "COURT_TYPE")
    private String courtType;

    @Column(name = "JUSTICE")
    private String justice;

    @Column(name = "PHONE")
    private String phone;

    @Column(name = "COURT_ADDRESS")
    private String courtAddress;

    @Column(name = "CITY")
    private String city;

    @Column(name = "DISTRICT")
    private String district;

    @Column(name = "ENTER_USER_ID", nullable = false)
    private String enterUserId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENTER_TIME", nullable = false)
    private Date enterTime;

    @Column(name = "MEMO")
    private String memo;

    @Column(name = "JUDGES_TYPE")
    private String judgesType;

    @Column(name = "CLERK_NAME")
    private String clerkName;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseSumNew;

    public String getCourtId() {
        return courtId;
    }

    public void setCourtId(String courtId) {
        this.courtId = courtId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getCourtName() {
        return courtName;
    }

    public void setCourtName(String courtName) {
        this.courtName = courtName;
    }

    public String getCourtType() {
        return courtType;
    }

    public void setCourtType(String courtType) {
        this.courtType = courtType;
    }

    public String getJustice() {
        return justice;
    }

    public void setJustice(String justice) {
        this.justice = justice;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCourtAddress() {
        return courtAddress;
    }

    public void setCourtAddress(String courtAddress) {
        this.courtAddress = courtAddress;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getEnterUserId() {
        return enterUserId;
    }

    public void setEnterUserId(String enterUserId) {
        this.enterUserId = enterUserId;
    }

    public Date getEnterTime() {
        return enterTime;
    }

    public void setEnterTime(Date enterTime) {
        this.enterTime = enterTime;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getJudgesType() {
        return judgesType;
    }

    public void setJudgesType(String judgesType) {
        this.judgesType = judgesType;
    }

    public String getClerkName() {
        return clerkName;
    }

    public void setClerkName(String clerkName) {
        this.clerkName = clerkName;
    }

    public String getCaseSumNew() {
        return caseSumNew;
    }

    public void setCaseSumNew(String caseSumNew) {
        this.caseSumNew = caseSumNew;
    }
}
