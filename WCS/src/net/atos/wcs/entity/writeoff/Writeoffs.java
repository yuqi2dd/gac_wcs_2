package net.atos.wcs.entity.writeoff;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Date;

/**
 * DbWriteoffs entity. @author MyEclipse Persistence Tools
 */

public class Writeoffs implements java.io.Serializable {

	// Fields

	private String writeoffId;
	private String caseId;
	private Long contractId; // 合同ID
	private String contractno;
	private String customername;
	private String writeOffFlag;
	private Date cmswriteoffdate;
	private String ncaWriteoffFlag;
	private String remark;
	private String cmsremark;
	private Date updatetime;
	private String userid;
	private Double cmsPackagePrincipal; // cms打包本金
	private Double cmsPackageInterest; // cms打包利息
	private Double cmsPackageCharge; // cms打包费用
	private Double packagePrincipal; // 打包本金(冲账后)
	private Double packageInterest; // 打包利息（冲账后）
	private Double packageCharge; // 打包费用(冲账后)
	private Double wcsInterest; // wcs产生利息
	private Double wcsCharge; // wcs产生费用
	private String status; // 核销状态
	private Date applyDate; // 转待核销日期
	private Timestamp checkTime; // 复核时间
	private String checkMan; // 复核人
	private Double applyPricipal; // 核销申请本金
	private Double applyInterest; // 核销申请利息
	private Double applyPenalty; // 核销申请罚息
	private Double applyCharge; // 核销申请费用
	private Date approvedDate; // 审核时间（申请CMS时输入）

	private BigDecimal totalWriteOffAmt; // 总核销金额
	private Double parkingFee; // 核销后收车费

	private String rejectReason; // 核销复核拒绝原因

	private Date ncaWriteoffDate;// 核销后不再追偿时间
	private Double limitInterest; // 用于监管的上限利息

	// Constructors

	public String getRejectReason() {
		return rejectReason;
	}

	public void setRejectReason(String rejectReason) {
		this.rejectReason = rejectReason;
	}

	/** default constructor */
	public Writeoffs() {
	}

	/** minimal constructor */
	public Writeoffs(String caseId) {
		this.caseId = caseId;
	}

	/** full constructor */
	public Writeoffs(String caseId, String contractno, String customername, String writeOffFlag, Date cmswriteoffdate, String ncaWriteoffFlag, String remark, String cmsremark,
			Date updatetime, String userid) {
		this.caseId = caseId;
		this.contractno = contractno;
		this.customername = customername;
		this.writeOffFlag = writeOffFlag;
		this.cmswriteoffdate = cmswriteoffdate;
		this.ncaWriteoffFlag = ncaWriteoffFlag;
		this.remark = remark;
		this.cmsremark = cmsremark;
		this.updatetime = updatetime;
		this.userid = userid;
	}

	// Property accessors

	public String getWriteoffId() {
		return this.writeoffId;
	}

	public void setWriteoffId(String writeoffId) {
		this.writeoffId = writeoffId;
	}

	public String getCaseId() {
		return this.caseId;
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
		return this.contractno;
	}

	public void setContractno(String contractno) {
		this.contractno = contractno;
	}

	public String getCustomername() {
		return this.customername;
	}

	public void setCustomername(String customername) {
		this.customername = customername;
	}

	public String getWriteOffFlag() {
		return this.writeOffFlag;
	}

	public void setWriteOffFlag(String writeOffFlag) {
		this.writeOffFlag = writeOffFlag;
	}

	public Date getCmswriteoffdate() {
		return this.cmswriteoffdate;
	}

	public void setCmswriteoffdate(Date cmswriteoffdate) {
		this.cmswriteoffdate = cmswriteoffdate;
	}

	public String getNcaWriteoffFlag() {
		return this.ncaWriteoffFlag;
	}

	public void setNcaWriteoffFlag(String ncaWriteoffFlag) {
		this.ncaWriteoffFlag = ncaWriteoffFlag;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public String getCmsremark() {
		return this.cmsremark;
	}

	public void setCmsremark(String cmsremark) {
		this.cmsremark = cmsremark;
	}

	public Date getUpdatetime() {
		return this.updatetime;
	}

	public void setUpdatetime(Date updatetime) {
		this.updatetime = updatetime;
	}

	public String getUserid() {
		return this.userid;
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

	public Timestamp getCheckTime() {
		return checkTime;
	}

	public void setCheckTime(Timestamp checkTime) {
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

	public BigDecimal getTotalWriteOffAmt() {
		BigDecimal totalWriteOffAmt = new BigDecimal((this.getApplyPricipal() == null ? 0 : this.getApplyPricipal())
				+ (this.getApplyInterest() == null ? 0 : this.getApplyInterest()) + (this.getApplyCharge() == null ? 0 : this.getApplyCharge())
				+ (this.getApplyPenalty() == null ? 0 : this.getApplyPenalty()));
		totalWriteOffAmt = totalWriteOffAmt.setScale(2, BigDecimal.ROUND_HALF_EVEN);
		return totalWriteOffAmt;
	}

	public Double getParkingFee() {
		return parkingFee;
	}

	public void setParkingFee(Double parkingFee) {
		this.parkingFee = parkingFee;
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