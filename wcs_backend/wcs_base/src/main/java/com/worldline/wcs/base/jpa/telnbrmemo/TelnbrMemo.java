package com.worldline.wcs.base.jpa.telnbrmemo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@IdClass(TelnbrMemoId.class)
@Table(name = "BD_TELNBR_MEMO")
public class TelnbrMemo {

    @Id
    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Id
    @Column(name = "TEL_NBR", length = 20)
    private String telNbr;

    @Column(name = "MEMO", length = 50)
    private String memo;

    @Column(name = "UPDATE_USER", length = 30)
    private String updateUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME")
    private Date updateTime;

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getTelNbr() {
        return telNbr;
    }

    public void setTelNbr(String telNbr) {
        this.telNbr = telNbr;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}
