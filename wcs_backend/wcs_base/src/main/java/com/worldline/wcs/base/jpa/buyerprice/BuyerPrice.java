package com.worldline.wcs.base.jpa.buyerprice;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_BUYER_PRICE")
public class BuyerPrice {

    @Id
    @Column(name = "BUYER_PRICE_ID", length = 32)
    private String buyerPriceId;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "BUYER_NAME", length = 50)
    private String buyerName;

@Column(name = "BUYER_PRICE")
    private Double buyerPrice;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "BUYER_PRICE_DATE")
    private Date buyerPriceDate;

    @Column(name = "BUYER_PHONE", length = 20)
    private String buyerPhone;

    @Column(name = "BUYER_PRICE_MODE", length = 20)
    private String buyerPriceMode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ADD_TIME")
    private Date addTime;

    @Column(name = "OPERATOR", length = 20)
    private String operator;

    public String getBuyerPriceId() {
        return buyerPriceId;
    }

    public void setBuyerPriceId(String buyerPriceId) {
        this.buyerPriceId = buyerPriceId;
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

    public String getBuyerName() {
        return buyerName;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public Double getBuyerPrice() {
        return buyerPrice;
    }

    public void setBuyerPrice(Double buyerPrice) {
        this.buyerPrice = buyerPrice;
    }

    public Date getBuyerPriceDate() {
        return buyerPriceDate;
    }

    public void setBuyerPriceDate(Date buyerPriceDate) {
        this.buyerPriceDate = buyerPriceDate;
    }

    public String getBuyerPhone() {
        return buyerPhone;
    }

    public void setBuyerPhone(String buyerPhone) {
        this.buyerPhone = buyerPhone;
    }

    public String getBuyerPriceMode() {
        return buyerPriceMode;
    }

    public void setBuyerPriceMode(String buyerPriceMode) {
        this.buyerPriceMode = buyerPriceMode;
    }

    public Date getAddTime() {
        return addTime;
    }

    public void setAddTime(Date addTime) {
        this.addTime = addTime;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }
}
