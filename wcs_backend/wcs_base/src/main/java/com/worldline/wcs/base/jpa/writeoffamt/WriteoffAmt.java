package com.worldline.wcs.base.jpa.writeoffamt;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "bd_writeoff_amt")
public class WriteoffAmt {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    @Column(name = "od_Interest_Amt", precision = 16, scale = 5)
    private BigDecimal odInterestAmt;

    @Column(name = "undue_Interest_Amt", precision = 16, scale = 5)
    private BigDecimal undueInterestAmt;

    @Column(name = "od_penalty_amt  ", precision = 16, scale = 5)
    private BigDecimal odPenaltyAmt;

    @Column(name = "et_charge", precision = 16, scale = 5)
    private BigDecimal etCharge;

    @Column(name = "od_Coll_Fee_Amt", precision = 16, scale = 5)
    private BigDecimal odCollFeeAmt;

    @Column(name = "liti_fee", precision = 16, scale = 5)
    private BigDecimal litiFee;

    @Column(name = "parking_fee", precision = 16, scale = 5)
    private BigDecimal parkingFee;

    @Column(name = "other_Fee", precision = 16, scale = 5)
    private BigDecimal otherFee;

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

    public BigDecimal getOdInterestAmt() {
        return odInterestAmt;
    }

    public void setOdInterestAmt(BigDecimal odInterestAmt) {
        this.odInterestAmt = odInterestAmt;
    }

    public BigDecimal getUndueInterestAmt() {
        return undueInterestAmt;
    }

    public void setUndueInterestAmt(BigDecimal undueInterestAmt) {
        this.undueInterestAmt = undueInterestAmt;
    }

    public BigDecimal getOdPenaltyAmt() {
        return odPenaltyAmt;
    }

    public void setOdPenaltyAmt(BigDecimal odPenaltyAmt) {
        this.odPenaltyAmt = odPenaltyAmt;
    }

    public BigDecimal getEtCharge() {
        return etCharge;
    }

    public void setEtCharge(BigDecimal etCharge) {
        this.etCharge = etCharge;
    }

    public BigDecimal getOdCollFeeAmt() {
        return odCollFeeAmt;
    }

    public void setOdCollFeeAmt(BigDecimal odCollFeeAmt) {
        this.odCollFeeAmt = odCollFeeAmt;
    }

    public BigDecimal getLitiFee() {
        return litiFee;
    }

    public void setLitiFee(BigDecimal litiFee) {
        this.litiFee = litiFee;
    }

    public BigDecimal getParkingFee() {
        return parkingFee;
    }

    public void setParkingFee(BigDecimal parkingFee) {
        this.parkingFee = parkingFee;
    }

    public BigDecimal getOtherFee() {
        return otherFee;
    }

    public void setOtherFee(BigDecimal otherFee) {
        this.otherFee = otherFee;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

}
