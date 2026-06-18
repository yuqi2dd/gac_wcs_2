package com.worldline.wcs.base.jpa.repossession;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "BD_OUTSOURCING_REPOSSESSION")
public class BdOutsourcingRepossession {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "OUTSOURCING_DATE", length = 10)
    private String outsourcingDate;

    @Column(name = "CONTRACT_NUMBER", length = 20)
    private String contractNumber;

    @Column(name = "CUSTOMER_NAME")
    private String customerName;

    @Column(name = "OUTSOURCING_TYPE", length = 50)
    private String outsourcingType;

    @Column(name = "OUTSOURCING_AMOUNT", length = 20)
    private String outsourcingAmount;

    @Column(name = "OCA_NAME")
    private String ocaName;

    @Column(name = "OCCUPATION", length = 20)
    private String occupation;

    @Column(name = "OVERDUE_DAYS", length = 5)
    private String overdueDays;

    @Column(name = "WHICH_HAND", length = 5)
    private String whichHand;

    @Column(name = "VEHICLE_IDENTIFICATION_NUMBER", length = 50)
    private String vehicleIdentificationNumber;

    @Column(name = "CAR_COLOR_OR_CONTRACT_NUMBER", length = 50)
    private String carColorOrContractNumber;

    @Column(name = "TER_DATE", length = 30)
    private String terDate;

    @Column(name = "REPOSSESSION_DATE")
    private String repossessionDate;

    @Column(name = "SEVEN_DAY_REPORT_DATE", length = 10)
    private String sevenDayReportDate;

    @Column(name = "SEVEN_DAY_REPORT_COMMENT")
    private String sevenDayReportComment;

    @Column(name = "THIRTY_DAY_REPORT_DATE", length = 10)
    private String thirtyDayReportDate;

    @Column(name = "THIRTY_DAY_REPORT_COMMENT")
    private String thirtyDayReportComment;

    @Column(name = "FOURTYFIVE_DAY_REPORT_DATE", length = 10)
    private String fourtyfiveDayReportDate;

    @Column(name = "FOURTYFIVE_DAY_REPORT_COMMENT")
    private String fourtyfiveDayReportComment;

    @Column(name = "FOURTYFIVE_DAY_AFTER_COMMENT")
    private String fourtyfiveDayAfterComment;

    @Column(name = "AMOUNT_COLLECTED", length = 20)
    private String amountCollected;

    @Column(name = "PAYMENT_COLLECTED_DATE", length = 10)
    private String paymentCollectedDate;

    @Column(name = "HOW_TIME_COLLECT_MONEY", length = 20)
    private String howTimeCollectMoney;

    @Column(name = "COMMISSION_RATE", length = 20)
    private String commissionRate;

    @Column(name = "COMMISSION_PAID", length = 20)
    private String commissionPaid;

    @Column(name = "FOLLOW_STATUS", length = 20)
    private String followStatus;

    @Column(name = "FOLLOW_NAME", length = 50)
    private String followName;

    @Column(name = "PAY_DATE", length = 30)
    private String payDate;

    @Column(name = "REPOSSESSION_TIME", length = 30)
    private String repossessionTime;

    @Column(name = "STORAGE_ADDRESS", length = 255)
    private String storageAddress;

    @Column(name = "HAND_OVER_CONTACT", length = 255)
    private String handOverContact;

    @Column(name = "CONTACT_NAME", length = 255)
    private String contactName;

    @Column(name = "KEY", length = 255)
    private String key;

    @Column(name = "REMARK", length = 255)
    private String remark;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOutsourcingDate() {
        return outsourcingDate;
    }

    public void setOutsourcingDate(String outsourcingDate) {
        this.outsourcingDate = outsourcingDate;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getOutsourcingType() {
        return outsourcingType;
    }

    public void setOutsourcingType(String outsourcingType) {
        this.outsourcingType = outsourcingType;
    }

    public String getOutsourcingAmount() {
        return outsourcingAmount;
    }

    public void setOutsourcingAmount(String outsourcingAmount) {
        this.outsourcingAmount = outsourcingAmount;
    }

    public String getOcaName() {
        return ocaName;
    }

    public void setOcaName(String ocaName) {
        this.ocaName = ocaName;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public String getOverdueDays() {
        return overdueDays;
    }

    public void setOverdueDays(String overdueDays) {
        this.overdueDays = overdueDays;
    }

    public String getWhichHand() {
        return whichHand;
    }

    public void setWhichHand(String whichHand) {
        this.whichHand = whichHand;
    }

    public String getVehicleIdentificationNumber() {
        return vehicleIdentificationNumber;
    }

    public void setVehicleIdentificationNumber(String vehicleIdentificationNumber) {
        this.vehicleIdentificationNumber = vehicleIdentificationNumber;
    }

    public String getCarColorOrContractNumber() {
        return carColorOrContractNumber;
    }

    public void setCarColorOrContractNumber(String carColorOrContractNumber) {
        this.carColorOrContractNumber = carColorOrContractNumber;
    }

    public String getTerDate() {
        return terDate;
    }

    public void setTerDate(String terDate) {
        this.terDate = terDate;
    }

    public String getRepossessionDate() {
        return repossessionDate;
    }

    public void setRepossessionDate(String repossessionDate) {
        this.repossessionDate = repossessionDate;
    }

    public String getSevenDayReportDate() {
        return sevenDayReportDate;
    }

    public void setSevenDayReportDate(String sevenDayReportDate) {
        this.sevenDayReportDate = sevenDayReportDate;
    }

    public String getSevenDayReportComment() {
        return sevenDayReportComment;
    }

    public void setSevenDayReportComment(String sevenDayReportComment) {
        this.sevenDayReportComment = sevenDayReportComment;
    }

    public String getThirtyDayReportDate() {
        return thirtyDayReportDate;
    }

    public void setThirtyDayReportDate(String thirtyDayReportDate) {
        this.thirtyDayReportDate = thirtyDayReportDate;
    }

    public String getThirtyDayReportComment() {
        return thirtyDayReportComment;
    }

    public void setThirtyDayReportComment(String thirtyDayReportComment) {
        this.thirtyDayReportComment = thirtyDayReportComment;
    }

    public String getFourtyfiveDayReportDate() {
        return fourtyfiveDayReportDate;
    }

    public void setFourtyfiveDayReportDate(String fourtyfiveDayReportDate) {
        this.fourtyfiveDayReportDate = fourtyfiveDayReportDate;
    }

    public String getFourtyfiveDayReportComment() {
        return fourtyfiveDayReportComment;
    }

    public void setFourtyfiveDayReportComment(String fourtyfiveDayReportComment) {
        this.fourtyfiveDayReportComment = fourtyfiveDayReportComment;
    }

    public String getFourtyfiveDayAfterComment() {
        return fourtyfiveDayAfterComment;
    }

    public void setFourtyfiveDayAfterComment(String fourtyfiveDayAfterComment) {
        this.fourtyfiveDayAfterComment = fourtyfiveDayAfterComment;
    }

    public String getAmountCollected() {
        return amountCollected;
    }

    public void setAmountCollected(String amountCollected) {
        this.amountCollected = amountCollected;
    }

    public String getPaymentCollectedDate() {
        return paymentCollectedDate;
    }

    public void setPaymentCollectedDate(String paymentCollectedDate) {
        this.paymentCollectedDate = paymentCollectedDate;
    }

    public String getHowTimeCollectMoney() {
        return howTimeCollectMoney;
    }

    public void setHowTimeCollectMoney(String howTimeCollectMoney) {
        this.howTimeCollectMoney = howTimeCollectMoney;
    }

    public String getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(String commissionRate) {
        this.commissionRate = commissionRate;
    }

    public String getCommissionPaid() {
        return commissionPaid;
    }

    public void setCommissionPaid(String commissionPaid) {
        this.commissionPaid = commissionPaid;
    }

    public String getFollowStatus() {
        return followStatus;
    }

    public void setFollowStatus(String followStatus) {
        this.followStatus = followStatus;
    }

    public String getFollowName() {
        return followName;
    }

    public void setFollowName(String followName) {
        this.followName = followName;
    }

    public String getPayDate() {
        return payDate;
    }

    public void setPayDate(String payDate) {
        this.payDate = payDate;
    }

    public String getRepossessionTime() {
        return repossessionTime;
    }

    public void setRepossessionTime(String repossessionTime) {
        this.repossessionTime = repossessionTime;
    }

    public String getStorageAddress() {
        return storageAddress;
    }

    public void setStorageAddress(String storageAddress) {
        this.storageAddress = storageAddress;
    }

    public String getHandOverContact() {
        return handOverContact;
    }

    public void setHandOverContact(String handOverContact) {
        this.handOverContact = handOverContact;
    }

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
