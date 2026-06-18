package com.worldline.wcs.base.jpa.writeoff;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_WRITEOFFS")
public class Writeoffs {

    @Id
    @Column(name = "WRITEOFF_ID", length = 32)
    private String writeoffId;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CONTRACT_ID")
    private Long contractId;

    @Column(name = "CONTRACTNO", length = 20)
    private String contractno;

    @Column(name = "CUSTOMERNAME")
    private String customername;

    @Column(name = "WRITE_OFF_FLAG", length = 1)
    private String writeOffFlag;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CMSWRITEOFFDATE")
    private Date cmswriteoffdate;

    @Column(name = "NCA_WRITEOFF_FLAG", length = 1)
    private String ncaWriteoffFlag;

    @Column(name = "REMARK", length = 2000)
    private String remark;

    @Column(name = "CMSREMARK", length = 2000)
    private String cmsremark;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "UPDATETIME")
    private Date updatetime;

    @Column(name = "USERID")
    private String userid;

@Column(name = "CMS_PACKAGE_PRINCIPAL")
    private Double cmsPackagePrincipal;

@Column(name = "CMS_PACKAGE_INTEREST")
    private Double cmsPackageInterest;

@Column(name = "CMS_PACKAGE_CHARGE")
    private Double cmsPackageCharge;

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

    @Column(name = "STATUS")
    private String status;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPLY_DATE")
    private Date applyDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CHECK_TIME")
    private Date checkTime;

    @Column(name = "CHECK_MAN")
    private String checkMan;

@Column(name = "APPLY_PRICIPAL")
    private Double applyPricipal;

@Column(name = "APPLY_INTEREST")
    private Double applyInterest;

@Column(name = "APPLY_PENALTY")
    private Double applyPenalty;

@Column(name = "APPLY_CHARGE")
    private Double applyCharge;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPROVED_DATE")
    private Date approvedDate;

@Column(name = "PARKING_FEE")
    private Double parkingFee;

    @Column(name = "CHECK_REJECT_REASON", length = 500)
    private String rejectReason;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "NCA_WRITEOFF_DATE")
    private Date ncaWriteoffDate;

@Column(name = "LIMIT_INTEREST")
    private Double limitInterest;

    public String getWriteoffId() {
        return writeoffId;
    }

    public void setWriteoffId(String writeoffId) {
        this.writeoffId = writeoffId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Long getContractId() {
        return contractId;
    }

    public void setContractId(Long contractId) {
        this.contractId = contractId;
    }

    public String getContractno() {
        return contractno;
    }

    public void setContractno(String contractno) {
        this.contractno = contractno;
    }

    public String getCustomername() {
        return customername;
    }

    public void setCustomername(String customername) {
        this.customername = customername;
    }

    public String getWriteOffFlag() {
        return writeOffFlag;
    }

    public void setWriteOffFlag(String writeOffFlag) {
        this.writeOffFlag = writeOffFlag;
    }

    public Date getCmswriteoffdate() {
        return cmswriteoffdate;
    }

    public void setCmswriteoffdate(Date cmswriteoffdate) {
        this.cmswriteoffdate = cmswriteoffdate;
    }

    public String getNcaWriteoffFlag() {
        return ncaWriteoffFlag;
    }

    public void setNcaWriteoffFlag(String ncaWriteoffFlag) {
        this.ncaWriteoffFlag = ncaWriteoffFlag;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCmsremark() {
        return cmsremark;
    }

    public void setCmsremark(String cmsremark) {
        this.cmsremark = cmsremark;
    }

    public Date getUpdatetime() {
        return updatetime;
    }

    public void setUpdatetime(Date updatetime) {
        this.updatetime = updatetime;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public Double getCmsPackagePrincipal() {
        return cmsPackagePrincipal;
    }

    public void setCmsPackagePrincipal(Double cmsPackagePrincipal) {
        this.cmsPackagePrincipal = cmsPackagePrincipal;
    }

    public Double getCmsPackageInterest() {
        return cmsPackageInterest;
    }

    public void setCmsPackageInterest(Double cmsPackageInterest) {
        this.cmsPackageInterest = cmsPackageInterest;
    }

    public Double getCmsPackageCharge() {
        return cmsPackageCharge;
    }

    public void setCmsPackageCharge(Double cmsPackageCharge) {
        this.cmsPackageCharge = cmsPackageCharge;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getApplyDate() {
        return applyDate;
    }

    public void setApplyDate(Date applyDate) {
        this.applyDate = applyDate;
    }

    public Date getCheckTime() {
        return checkTime;
    }

    public void setCheckTime(Date checkTime) {
        this.checkTime = checkTime;
    }

    public String getCheckMan() {
        return checkMan;
    }

    public void setCheckMan(String checkMan) {
        this.checkMan = checkMan;
    }

    public Double getApplyPricipal() {
        return applyPricipal;
    }

    public void setApplyPricipal(Double applyPricipal) {
        this.applyPricipal = applyPricipal;
    }

    public Double getApplyInterest() {
        return applyInterest;
    }

    public void setApplyInterest(Double applyInterest) {
        this.applyInterest = applyInterest;
    }

    public Double getApplyPenalty() {
        return applyPenalty;
    }

    public void setApplyPenalty(Double applyPenalty) {
        this.applyPenalty = applyPenalty;
    }

    public Double getApplyCharge() {
        return applyCharge;
    }

    public void setApplyCharge(Double applyCharge) {
        this.applyCharge = applyCharge;
    }

    public Date getApprovedDate() {
        return approvedDate;
    }

    public void setApprovedDate(Date approvedDate) {
        this.approvedDate = approvedDate;
    }

    public Double getParkingFee() {
        return parkingFee;
    }

    public void setParkingFee(Double parkingFee) {
        this.parkingFee = parkingFee;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public Date getNcaWriteoffDate() {
        return ncaWriteoffDate;
    }

    public void setNcaWriteoffDate(Date ncaWriteoffDate) {
        this.ncaWriteoffDate = ncaWriteoffDate;
    }

    public Double getLimitInterest() {
        return limitInterest;
    }

    public void setLimitInterest(Double limitInterest) {
        this.limitInterest = limitInterest;
    }
}
