package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "PM_AGENT")
public class Agent {

    @Id
    @Column(name = "AGENT_CODE", length = 20)
    private String agentCode;

    @Column(name = "AGENT_NAME", length = 150)
    private String agentName;

    @Column(name = "AGENT_TYPE", length = 60)
    private String agentType;

    @Column(name = "ADDRESS", length = 300)
    private String address;

    @Column(name = "CITY", length = 60)
    private String city;

    @Column(name = "POSTCODE", length = 12)
    private String postcode;

    @Column(name = "CORPORATION_NAME", length = 60)
    private String corporationName;

    @Column(name = "ENROL_FUND", length = 20)
    private String enrolFund;

    @Column(name = "CONTACT_PERSON", length = 90)
    private String contactPerson;

    @Column(name = "CONTACT_PHONE", length = 40)
    private String contactPhone;

    @Column(name = "EMAIL", length = 80)
    private String email;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "START_DATE")
    private Date startDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "END_DATE")
    private Date endDate;

    @Column(name = "MANAGE_CITY", length = 150)
    private String manageCity;

    @Column(name = "MEMO", length = 300)
    private String memo;

    @Column(name = "CSNUM_OF_CUR_BATCH")
    private Long csnumOfCurBatch;

    @Column(name = "FEE_DATE")
    private Long feeDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "LAST_FEE_DATE")
    private Date lastFeeDate;

    @Column(name = "NUMOFCASES")
    private Long numofcases;

    @Column(name = "TOTAL_PLACEMENT_AMT")
    private Long totalPlacementAmt;

    @Column(name = "NUMOFREBACKCASES")
    private Long numofrebackcases;

    @Column(name = "TOTAL_REBACK_AMT")
    private Long totalRebackAmt;

    @Column(name = "STATUS", length = 2)
    private String status;

    public String getAgentCode() {
        return agentCode;
    }

    public void setAgentCode(String agentCode) {
        this.agentCode = agentCode;
    }

    public String getAgentName() {
        return agentName;
    }

    public void setAgentName(String agentName) {
        this.agentName = agentName;
    }

    public String getAgentType() {
        return agentType;
    }

    public void setAgentType(String agentType) {
        this.agentType = agentType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public String getCorporationName() {
        return corporationName;
    }

    public void setCorporationName(String corporationName) {
        this.corporationName = corporationName;
    }

    public String getEnrolFund() {
        return enrolFund;
    }

    public void setEnrolFund(String enrolFund) {
        this.enrolFund = enrolFund;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public String getManageCity() {
        return manageCity;
    }

    public void setManageCity(String manageCity) {
        this.manageCity = manageCity;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public Long getCsnumOfCurBatch() {
        return csnumOfCurBatch;
    }

    public void setCsnumOfCurBatch(Long csnumOfCurBatch) {
        this.csnumOfCurBatch = csnumOfCurBatch;
    }

    public Long getFeeDate() {
        return feeDate;
    }

    public void setFeeDate(Long feeDate) {
        this.feeDate = feeDate;
    }

    public Date getLastFeeDate() {
        return lastFeeDate;
    }

    public void setLastFeeDate(Date lastFeeDate) {
        this.lastFeeDate = lastFeeDate;
    }

    public Long getNumofcases() {
        return numofcases;
    }

    public void setNumofcases(Long numofcases) {
        this.numofcases = numofcases;
    }

    public Long getTotalPlacementAmt() {
        return totalPlacementAmt;
    }

    public void setTotalPlacementAmt(Long totalPlacementAmt) {
        this.totalPlacementAmt = totalPlacementAmt;
    }

    public Long getNumofrebackcases() {
        return numofrebackcases;
    }

    public void setNumofrebackcases(Long numofrebackcases) {
        this.numofrebackcases = numofrebackcases;
    }

    public Long getTotalRebackAmt() {
        return totalRebackAmt;
    }

    public void setTotalRebackAmt(Long totalRebackAmt) {
        this.totalRebackAmt = totalRebackAmt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
