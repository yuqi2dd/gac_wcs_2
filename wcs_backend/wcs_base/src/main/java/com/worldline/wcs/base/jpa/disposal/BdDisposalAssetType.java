package com.worldline.wcs.base.jpa.disposal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_DISPOSAL_ASSET_TYPE")
public class BdDisposalAssetType {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "ORDER_SEQ", length = 20)
    private String orderSeq;

    @Column(name = "CUSTOMER_NAME")
    private String customerName;

    @Column(name = "CONTRACT_ID", length = 20)
    private String contractId;

    @Column(name = "VICHICLE_NO", length = 50)
    private String vichicleNo;

    @Column(name = "CAR_TYPE", length = 50)
    private String carType;

    @Column(name = "ASSET_REGIST_DATE", length = 30)
    private String assetRegistDate;

    @Column(name = "REPOSSESSED_DATE", length = 20)
    private String repossessedDate;

    @Column(name = "CURRENT_STATUS", length = 20)
    private String currentStatus;

    @Column(name = "EXECUTE_INFO", length = 500)
    private String executeInfo;

    @Column(name = "SALES_PROGRESS", length = 50)
    private String salesProgress;

    @Column(name = "EXPECTED_COMPLETED", length = 20)
    private String expectedCompleted;

    @Column(name = "FOLLOW_INFO", length = 500)
    private String followInfo;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOrderSeq() {
        return orderSeq;
    }

    public void setOrderSeq(String orderSeq) {
        this.orderSeq = orderSeq;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getContractId() {
        return contractId;
    }

    public void setContractId(String contractId) {
        this.contractId = contractId;
    }

    public String getVichicleNo() {
        return vichicleNo;
    }

    public void setVichicleNo(String vichicleNo) {
        this.vichicleNo = vichicleNo;
    }

    public String getCarType() {
        return carType;
    }

    public void setCarType(String carType) {
        this.carType = carType;
    }

    public String getAssetRegistDate() {
        return assetRegistDate;
    }

    public void setAssetRegistDate(String assetRegistDate) {
        this.assetRegistDate = assetRegistDate;
    }

    public String getRepossessedDate() {
        return repossessedDate;
    }

    public void setRepossessedDate(String repossessedDate) {
        this.repossessedDate = repossessedDate;
    }

    public String getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(String currentStatus) {
        this.currentStatus = currentStatus;
    }

    public String getExecuteInfo() {
        return executeInfo;
    }

    public void setExecuteInfo(String executeInfo) {
        this.executeInfo = executeInfo;
    }

    public String getSalesProgress() {
        return salesProgress;
    }

    public void setSalesProgress(String salesProgress) {
        this.salesProgress = salesProgress;
    }

    public String getExpectedCompleted() {
        return expectedCompleted;
    }

    public void setExpectedCompleted(String expectedCompleted) {
        this.expectedCompleted = expectedCompleted;
    }

    public String getFollowInfo() {
        return followInfo;
    }

    public void setFollowInfo(String followInfo) {
        this.followInfo = followInfo;
    }
}
