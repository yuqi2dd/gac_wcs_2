package com.worldline.wcs.base.jpa.disposaldetail;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_DISPOSAL_ASSET_DETAIL")
public class BdDisposalAssetDetail {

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

    @Column(name = "ASSET_REGIST_DATE", length = 10)
    private String assetRegistDate;

    @Column(name = "REPOSSESSED_DATE", length = 10)
    private String repossessedDate;

    @Column(name = "CAR_PRICE", length = 20)
    private String carPrice;

    @Column(name = "AMOUNT_FINANCED", length = 20)
    private String amountFinanced;

    @Column(name = "RETURN_CLIENT_DATE", length = 20)
    private String returnClientDate;

    @Column(name = "ESTIMATE_PRICE", length = 20)
    private String estimatePrice;

    @Column(name = "THIRDPARTY_ESTIMATED_PRICE", length = 20)
    private String thirdpartyEstimatedPrice;

    @Column(name = "ESTIMATING_PROBLEM")
    private String estimatingProblem;

    @Column(name = "QUPTATION1", length = 20)
    private String quptation1;

    @Column(name = "QUPTATION2", length = 20)
    private String quptation2;

    @Column(name = "QUPTATION3", length = 20)
    private String quptation3;

    @Column(name = "RECEIVED_AMOUNT", length = 20)
    private String receivedAmount;

    @Column(name = "ET_DATE", length = 20)
    private String etDate;

    @Column(name = "PRICIPAL_AMOUNT", length = 20)
    private String pricipalAmount;

    @Column(name = "PRINCIPAL_OUTSTANDING", length = 20)
    private String principalOutstanding;

    @Column(name = "OVERDUE_RENTALS", length = 20)
    private String overdueRentals;

    @Column(name = "INTEREST_RECEIVABLES", length = 20)
    private String interestReceivables;

    @Column(name = "ET_PCT", length = 20)
    private String etPct;

    @Column(name = "OUTSTANDING_OVERDUE_INTEREST", length = 20)
    private String outstandingOverdueInterest;

    @Column(name = "TOTAL_AMOUNT", length = 20)
    private String totalAmount;

    @Column(name = "SUNDRY_CHARGES", length = 20)
    private String sundryCharges;

    @Column(name = "STORAGE_ADDRESS", length = 255)
    private String storageAddress;

    @Column(name = "REPOSSESSION_AGENCY")
    private String repossessionAgency;

    @Column(name = "HANDOVER_PERSON")
    private String handoverPerson;

    @Column(name = "KEY_KEEPER")
    private String keyKeeper;

    @Column(name = "OVERDUE_REASON")
    private String overdueReason;

    @Column(name = "NEXT_STEP")
    private String nextStep;

    @Column(name = "STATUS", length = 20)
    private String status;

    @Column(name = "NOTES", length = 500)
    private String notes;

    @Column(name = "REMARK", length = 500)
    private String remark;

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

    public String getCarPrice() {
        return carPrice;
    }

    public void setCarPrice(String carPrice) {
        this.carPrice = carPrice;
    }

    public String getAmountFinanced() {
        return amountFinanced;
    }

    public void setAmountFinanced(String amountFinanced) {
        this.amountFinanced = amountFinanced;
    }

    public String getReturnClientDate() {
        return returnClientDate;
    }

    public void setReturnClientDate(String returnClientDate) {
        this.returnClientDate = returnClientDate;
    }

    public String getEstimatePrice() {
        return estimatePrice;
    }

    public void setEstimatePrice(String estimatePrice) {
        this.estimatePrice = estimatePrice;
    }

    public String getThirdpartyEstimatedPrice() {
        return thirdpartyEstimatedPrice;
    }

    public void setThirdpartyEstimatedPrice(String thirdpartyEstimatedPrice) {
        this.thirdpartyEstimatedPrice = thirdpartyEstimatedPrice;
    }

    public String getEstimatingProblem() {
        return estimatingProblem;
    }

    public void setEstimatingProblem(String estimatingProblem) {
        this.estimatingProblem = estimatingProblem;
    }

    public String getQuptation1() {
        return quptation1;
    }

    public void setQuptation1(String quptation1) {
        this.quptation1 = quptation1;
    }

    public String getQuptation2() {
        return quptation2;
    }

    public void setQuptation2(String quptation2) {
        this.quptation2 = quptation2;
    }

    public String getQuptation3() {
        return quptation3;
    }

    public void setQuptation3(String quptation3) {
        this.quptation3 = quptation3;
    }

    public String getReceivedAmount() {
        return receivedAmount;
    }

    public void setReceivedAmount(String receivedAmount) {
        this.receivedAmount = receivedAmount;
    }

    public String getEtDate() {
        return etDate;
    }

    public void setEtDate(String etDate) {
        this.etDate = etDate;
    }

    public String getPricipalAmount() {
        return pricipalAmount;
    }

    public void setPricipalAmount(String pricipalAmount) {
        this.pricipalAmount = pricipalAmount;
    }

    public String getPrincipalOutstanding() {
        return principalOutstanding;
    }

    public void setPrincipalOutstanding(String principalOutstanding) {
        this.principalOutstanding = principalOutstanding;
    }

    public String getOverdueRentals() {
        return overdueRentals;
    }

    public void setOverdueRentals(String overdueRentals) {
        this.overdueRentals = overdueRentals;
    }

    public String getInterestReceivables() {
        return interestReceivables;
    }

    public void setInterestReceivables(String interestReceivables) {
        this.interestReceivables = interestReceivables;
    }

    public String getEtPct() {
        return etPct;
    }

    public void setEtPct(String etPct) {
        this.etPct = etPct;
    }

    public String getOutstandingOverdueInterest() {
        return outstandingOverdueInterest;
    }

    public void setOutstandingOverdueInterest(String outstandingOverdueInterest) {
        this.outstandingOverdueInterest = outstandingOverdueInterest;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getSundryCharges() {
        return sundryCharges;
    }

    public void setSundryCharges(String sundryCharges) {
        this.sundryCharges = sundryCharges;
    }

    public String getStorageAddress() {
        return storageAddress;
    }

    public void setStorageAddress(String storageAddress) {
        this.storageAddress = storageAddress;
    }

    public String getRepossessionAgency() {
        return repossessionAgency;
    }

    public void setRepossessionAgency(String repossessionAgency) {
        this.repossessionAgency = repossessionAgency;
    }

    public String getHandoverPerson() {
        return handoverPerson;
    }

    public void setHandoverPerson(String handoverPerson) {
        this.handoverPerson = handoverPerson;
    }

    public String getKeyKeeper() {
        return keyKeeper;
    }

    public void setKeyKeeper(String keyKeeper) {
        this.keyKeeper = keyKeeper;
    }

    public String getOverdueReason() {
        return overdueReason;
    }

    public void setOverdueReason(String overdueReason) {
        this.overdueReason = overdueReason;
    }

    public String getNextStep() {
        return nextStep;
    }

    public void setNextStep(String nextStep) {
        this.nextStep = nextStep;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
