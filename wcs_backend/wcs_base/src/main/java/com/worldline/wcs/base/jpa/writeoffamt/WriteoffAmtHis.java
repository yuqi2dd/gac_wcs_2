package com.worldline.wcs.base.jpa.writeoffamt;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "bd_writeoff_amt_his")
public class WriteoffAmtHis {

    @Id
    @Column(name = "id", length = 42)
    private String id;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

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

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "OPERATE_USERID", length = 60)
    private String operateUserid;

    @Column(name = "OPERATE_FLAG", length = 1)
    private String operateFlag;

    @Column(name = "WAIVEOFF_ID", length = 32)
    private String waiveoffId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "OPERATE_TIME")
    private Date operateTime;

    @Column(name = "OVERDUE_DD")
    private Integer overdueDD;

    @Column(name = "STATUS", length = 1)
    private String status;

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

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getOperateUserid() {
        return operateUserid;
    }

    public void setOperateUserid(String operateUserid) {
        this.operateUserid = operateUserid;
    }

    public String getOperateFlag() {
        return operateFlag;
    }

    public void setOperateFlag(String operateFlag) {
        this.operateFlag = operateFlag;
    }

    public String getWaiveoffId() {
        return waiveoffId;
    }

    public void setWaiveoffId(String waiveoffId) {
        this.waiveoffId = waiveoffId;
    }

    public Date getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(Date operateTime) {
        this.operateTime = operateTime;
    }

    public Integer getOverdueDD() {
        return overdueDD;
    }

    public void setOverdueDD(Integer overdueDD) {
        this.overdueDD = overdueDD;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
