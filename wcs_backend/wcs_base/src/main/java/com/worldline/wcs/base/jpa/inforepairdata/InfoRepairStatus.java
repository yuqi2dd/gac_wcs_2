package com.worldline.wcs.base.jpa.inforepairdata;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "ct_info_repair_status")
public class InfoRepairStatus {

    @Id
    @Column(name = "case_Id", length = 20)
    private String caseId;

    @Column(name = "contract_No", length = 20)
    private String contractNo;

    @Column(name = "status", length = 1000)
    private String status;

    @Column(name = "update_User", length = 20)
    private String updateUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "update_Time")
    private Date updateTime;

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
