package com.worldline.wcs.base.jpa.repossessionprocess;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_REPOSS_PROCESS")
public class RepossProcess {

    @Id
    @Column(name = "id", length = 32)
    private String id;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO", length = 20)
    private String contractNo;

    @Column(name = "COLLECTION_PART", length = 100)
    private String collectionPart;

@Column(name = "CLINCH_PRICE")
    private Double clinchPrice;

    @Column(name = "SELLVEHICLEDAYS")
    private Integer sellvehicledays;

    @Column(name = "DAYS_FROM_STANDARDSELL")
    private Integer daysFromStandardsell;

    @Column(name = "CAR_HANDLE_MODE", length = 50)
    private String carHandleMode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CAR_PUT_TIME")
    private Date carPutTime;

    @Column(name = "BUYER_NAME", length = 100)
    private String buyerName;

    @Column(name = "BUYER_PHONE", length = 20)
    private String buyerPhone;

    @Column(name = "BUYER_WORK_UNIT", length = 100)
    private String buyerWorkUnit;

    @Column(name = "BUYER_ID", length = 20)
    private String buyerId;

    @Column(name = "SIGN_CONTRACT", length = 1)
    private String signContract;

    @Column(name = "DISCHARGE_MODE", length = 1200)
    private String dischargeMode;

@Column(name = "SELL_DEBT_AGIO")
    private Double sellDebtAgio;

@Column(name = "REDUCE_FEES")
    private Double reduceFees;

@Column(name = "REDUCE_INT")
    private Double reduceInt;

@Column(name = "WRITE_OFF_INT")
    private Double writeOffInt;

@Column(name = "WRITE_OFF_BALANCE")
    private Double writeOffBalance;

    @Column(name = "DEBT_EXPECT", length = 1)
    private String debtExpect;

    @Column(name = "VIOLATE_REGULATION_INFO", length = 2000)
    private String violateRegulationInfo;

    @Column(name = "USER_ID", length = 50)
    private String userId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CAR_SELL_TIME")
    private Date carSellTime;

    @Column(name = "collection_Part_Info", length = 1000)
    private String collectionPartInfo;

    @Column(name = "ESTIMATE_VALUE")
    private String estimateValue;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getCollectionPart() {
        return collectionPart;
    }

    public void setCollectionPart(String collectionPart) {
        this.collectionPart = collectionPart;
    }

    public Double getClinchPrice() {
        return clinchPrice;
    }

    public void setClinchPrice(Double clinchPrice) {
        this.clinchPrice = clinchPrice;
    }

    public Integer getSellvehicledays() {
        return sellvehicledays;
    }

    public void setSellvehicledays(Integer sellvehicledays) {
        this.sellvehicledays = sellvehicledays;
    }

    public Integer getDaysFromStandardsell() {
        return daysFromStandardsell;
    }

    public void setDaysFromStandardsell(Integer daysFromStandardsell) {
        this.daysFromStandardsell = daysFromStandardsell;
    }

    public String getCarHandleMode() {
        return carHandleMode;
    }

    public void setCarHandleMode(String carHandleMode) {
        this.carHandleMode = carHandleMode;
    }

    public Date getCarPutTime() {
        return carPutTime;
    }

    public void setCarPutTime(Date carPutTime) {
        this.carPutTime = carPutTime;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public String getBuyerPhone() {
        return buyerPhone;
    }

    public void setBuyerPhone(String buyerPhone) {
        this.buyerPhone = buyerPhone;
    }

    public String getBuyerWorkUnit() {
        return buyerWorkUnit;
    }

    public void setBuyerWorkUnit(String buyerWorkUnit) {
        this.buyerWorkUnit = buyerWorkUnit;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public String getSignContract() {
        return signContract;
    }

    public void setSignContract(String signContract) {
        this.signContract = signContract;
    }

    public String getDischargeMode() {
        return dischargeMode;
    }

    public void setDischargeMode(String dischargeMode) {
        this.dischargeMode = dischargeMode;
    }

    public Double getSellDebtAgio() {
        return sellDebtAgio;
    }

    public void setSellDebtAgio(Double sellDebtAgio) {
        this.sellDebtAgio = sellDebtAgio;
    }

    public Double getReduceFees() {
        return reduceFees;
    }

    public void setReduceFees(Double reduceFees) {
        this.reduceFees = reduceFees;
    }

    public Double getReduceInt() {
        return reduceInt;
    }

    public void setReduceInt(Double reduceInt) {
        this.reduceInt = reduceInt;
    }

    public Double getWriteOffInt() {
        return writeOffInt;
    }

    public void setWriteOffInt(Double writeOffInt) {
        this.writeOffInt = writeOffInt;
    }

    public Double getWriteOffBalance() {
        return writeOffBalance;
    }

    public void setWriteOffBalance(Double writeOffBalance) {
        this.writeOffBalance = writeOffBalance;
    }

    public String getDebtExpect() {
        return debtExpect;
    }

    public void setDebtExpect(String debtExpect) {
        this.debtExpect = debtExpect;
    }

    public String getViolateRegulationInfo() {
        return violateRegulationInfo;
    }

    public void setViolateRegulationInfo(String violateRegulationInfo) {
        this.violateRegulationInfo = violateRegulationInfo;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Date getCarSellTime() {
        return carSellTime;
    }

    public void setCarSellTime(Date carSellTime) {
        this.carSellTime = carSellTime;
    }

    public String getCollectionPartInfo() {
        return collectionPartInfo;
    }

    public void setCollectionPartInfo(String collectionPartInfo) {
        this.collectionPartInfo = collectionPartInfo;
    }

    public String getEstimateValue() {
        return estimateValue;
    }

    public void setEstimateValue(String estimateValue) {
        this.estimateValue = estimateValue;
    }
}
