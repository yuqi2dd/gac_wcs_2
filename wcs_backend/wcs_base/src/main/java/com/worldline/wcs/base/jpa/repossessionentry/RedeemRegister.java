package com.worldline.wcs.base.jpa.repossessionentry;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_REDEEM_REGISTER")
public class RedeemRegister {

    @Id
    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Column(name = "CONTRACT_NO", length = 20)
    private String contractNo;

    @Column(name = "CAR_HANDLE_MODE", length = 10)
    private String carHandleMode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CAR_PUT_TIME")
    private Date carPutTime;

    @Column(name = "TRANSACTION_PRICE")
    private Double transactionPrice;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "OPT_TIME")
    private Date optTime;

    @Column(name = "OPT_USER", length = 30)
    private String optUser;

    @Column(name = "OPT_POSITION", length = 20)
    private String optPosition;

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

    public Double getTransactionPrice() {
        return transactionPrice;
    }

    public void setTransactionPrice(Double transactionPrice) {
        this.transactionPrice = transactionPrice;
    }

    public Date getOptTime() {
        return optTime;
    }

    public void setOptTime(Date optTime) {
        this.optTime = optTime;
    }

    public String getOptUser() {
        return optUser;
    }

    public void setOptUser(String optUser) {
        this.optUser = optUser;
    }

    public String getOptPosition() {
        return optPosition;
    }

    public void setOptPosition(String optPosition) {
        this.optPosition = optPosition;
    }
}
