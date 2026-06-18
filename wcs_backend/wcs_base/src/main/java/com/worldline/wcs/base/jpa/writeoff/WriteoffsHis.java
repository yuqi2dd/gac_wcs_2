package com.worldline.wcs.base.jpa.writeoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_WRITEOFFS_HIS")
public class WriteoffsHis {

    @Id
    @Column(name = "ID", length = 42)
    private String id;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CONTRACTNO", length = 20)
    private String contractno;

@Column(name = "PACKAGE_PRINCIPAL")
    private Double packagePrincipal;

@Column(name = "PACKAGE_INTEREST")
    private Double packageInterest;

@Column(name = "PACKAGE_CHARGE")
    private Double packageCharge;

@Column(name = "WCS_INTEREST")
    private Double wcsInterest;

@Column(name = "WCS_CHARGE")
    private Double wcsCharge;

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

    @Column(name = "goback_user", length = 60)
    private String gobackUser;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "goback_time")
    private Date gobackTime;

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

    public String getContractno() {
        return contractno;
    }

    public void setContractno(String contractno) {
        this.contractno = contractno;
    }

    public Double getPackagePrincipal() {
        return packagePrincipal;
    }

    public void setPackagePrincipal(Double packagePrincipal) {
        this.packagePrincipal = packagePrincipal;
    }

    public Double getPackageInterest() {
        return packageInterest;
    }

    public void setPackageInterest(Double packageInterest) {
        this.packageInterest = packageInterest;
    }

    public Double getPackageCharge() {
        return packageCharge;
    }

    public void setPackageCharge(Double packageCharge) {
        this.packageCharge = packageCharge;
    }

    public Double getWcsInterest() {
        return wcsInterest;
    }

    public void setWcsInterest(Double wcsInterest) {
        this.wcsInterest = wcsInterest;
    }

    public Double getWcsCharge() {
        return wcsCharge;
    }

    public void setWcsCharge(Double wcsCharge) {
        this.wcsCharge = wcsCharge;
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

    public String getGobackUser() {
        return gobackUser;
    }

    public void setGobackUser(String gobackUser) {
        this.gobackUser = gobackUser;
    }

    public Date getGobackTime() {
        return gobackTime;
    }

    public void setGobackTime(Date gobackTime) {
        this.gobackTime = gobackTime;
    }
}
