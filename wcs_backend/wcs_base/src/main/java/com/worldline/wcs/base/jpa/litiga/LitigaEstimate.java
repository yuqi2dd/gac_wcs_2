package com.worldline.wcs.base.jpa.litiga;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "PM_LITIGA_ESTIMATE")
public class LitigaEstimate {

    @Id
    @Column(name = "ESTIMATE_ID")
    private String estimateId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "ORG_NAME", nullable = false)
    private String orgName;

    @Column(name = "ORG_ADDRESS", length = 300)
    private String orgAddress;

    @Column(name = "LINKMAN")
    private String linkman;

    @Column(name = "PHONE")
    private String phone;

    @Column(name = "AGENCY_PROPERTY")
    private String agencyProperty;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ESTIMATE_TIME")
    private Date estimateTime;

    @Column(name = "ESTIMATE_AMOUNT")
    private BigDecimal estimateAmount;

    @Column(name = "MEMO")
    private String memo;

    @Column(name = "ENTER_USER_ID", nullable = false)
    private String enterUserId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ENTER_TIME", nullable = false)
    private Date enterTime;

    @Column(name = "STARTING_PRICE")
    private Long startingPrice;

    @Column(name = "AUCTION_PRICE")
    private Long auctionPrice;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseSumNew;

    public String getEstimateId() {
        return estimateId;
    }

    public void setEstimateId(String estimateId) {
        this.estimateId = estimateId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public String getOrgName() {
        return orgName;
    }

    public void setOrgName(String orgName) {
        this.orgName = orgName;
    }

    public String getOrgAddress() {
        return orgAddress;
    }

    public void setOrgAddress(String orgAddress) {
        this.orgAddress = orgAddress;
    }

    public String getLinkman() {
        return linkman;
    }

    public void setLinkman(String linkman) {
        this.linkman = linkman;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAgencyProperty() {
        return agencyProperty;
    }

    public void setAgencyProperty(String agencyProperty) {
        this.agencyProperty = agencyProperty;
    }

    public Date getEstimateTime() {
        return estimateTime;
    }

    public void setEstimateTime(Date estimateTime) {
        this.estimateTime = estimateTime;
    }

    public BigDecimal getEstimateAmount() {
        return estimateAmount;
    }

    public void setEstimateAmount(BigDecimal estimateAmount) {
        this.estimateAmount = estimateAmount;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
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

    public Long getStartingPrice() {
        return startingPrice;
    }

    public void setStartingPrice(Long startingPrice) {
        this.startingPrice = startingPrice;
    }

    public Long getAuctionPrice() {
        return auctionPrice;
    }

    public void setAuctionPrice(Long auctionPrice) {
        this.auctionPrice = auctionPrice;
    }

    public String getCaseSumNew() {
        return caseSumNew;
    }

    public void setCaseSumNew(String caseSumNew) {
        this.caseSumNew = caseSumNew;
    }
}
