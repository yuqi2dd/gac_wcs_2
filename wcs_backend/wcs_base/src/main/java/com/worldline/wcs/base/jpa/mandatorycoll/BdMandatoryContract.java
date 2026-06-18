package com.worldline.wcs.base.jpa.mandatorycoll;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_MANDATORY_CONTRACT")
public class BdMandatoryContract {

    @Id
    @Column(name = "ID", length = 32)
    private String id;

    @Column(name = "contract_No")
    private String contractNo;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "STAGE_TAG", length = 20)
    private String stageTag;

    @Column(name = "OUT_TAG", length = 20)
    private String outTag;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "IN_TIME")
    private Date inTime;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "OUT_TIME")
    private Date outTime;

    @Column(name = "UPDATE_USER", length = 30)
    private String updateUser;

    @Column(name = "IN_CASE", length = 20)
    private String inCase;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATE_TIME")
    private Date updateTime;

    @Column(name = "UNION_CERTIFICATE", length = 1024)
    private String unionCertificate;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getStageTag() {
        return stageTag;
    }

    public void setStageTag(String stageTag) {
        this.stageTag = stageTag;
    }

    public String getOutTag() {
        return outTag;
    }

    public void setOutTag(String outTag) {
        this.outTag = outTag;
    }

    public Date getInTime() {
        return inTime;
    }

    public void setInTime(Date inTime) {
        this.inTime = inTime;
    }

    public Date getOutTime() {
        return outTime;
    }

    public void setOutTime(Date outTime) {
        this.outTime = outTime;
    }

    public String getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(String updateUser) {
        this.updateUser = updateUser;
    }

    public String getInCase() {
        return inCase;
    }

    public void setInCase(String inCase) {
        this.inCase = inCase;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public String getUnionCertificate() {
        return unionCertificate;
    }

    public void setUnionCertificate(String unionCertificate) {
        this.unionCertificate = unionCertificate;
    }
}
