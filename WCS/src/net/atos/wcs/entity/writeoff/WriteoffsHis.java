package net.atos.wcs.entity.writeoff;

import java.sql.Timestamp;

import workbench.utils.DateUtils;

// default package

/**
 * WriteoffsHis entity. @author MyEclipse Persistence Tools
 */

public class WriteoffsHis implements java.io.Serializable {

	// Fields

	private String id;
	private String caseId;
	private String contractno;
	private Double packagePrincipal;
	private Double packageInterest;
	private Double packageCharge;
	private Double wcsInterest;
	private Double wcsCharge;
	private Long contractId;
	private String operateUserid;
	private String operateFlag;
	private String waiveoffId;
	private Timestamp operateTime;
	private String gobackUser;
	private Timestamp gobackTime;

	private Integer overdueDD; // ÓâÆÚÌìÊý
	private String status;

	// Constructors
	public WriteoffsHis(Writeoffs writeoffs, String operateUserid, String operateFlag, String waiveoffId) {
		this.caseId = writeoffs.getCaseId();
		this.contractno = writeoffs.getContractno();
		this.packagePrincipal = writeoffs.getPackagePrincipal();
		this.packageInterest = writeoffs.getPackageInterest();
		this.packageCharge = writeoffs.getPackageCharge();
		this.wcsInterest = writeoffs.getWcsInterest();
		this.wcsCharge = writeoffs.getWcsCharge();
		this.contractId = writeoffs.getContractId();

		this.operateUserid = operateUserid;
		this.operateFlag = operateFlag;
		this.waiveoffId = waiveoffId;

		// this.operateTime = new Timestamp(System.currentTimeMillis());
		this.operateTime = new Timestamp(DateUtils.getBusinessDate("0001").getTime());
	}

	public WriteoffsHis(String operateUserid, String operateFlag, String waiveoffId) {
		this.operateUserid = operateUserid;
		this.operateFlag = operateFlag;
		this.waiveoffId = waiveoffId;

		// this.operateTime = new Timestamp(System.currentTimeMillis());
		this.operateTime = new Timestamp(DateUtils.getBusinessDate("0001").getTime());
	}

	/** default constructor */
	public WriteoffsHis() {
		// this.operateTime = new Timestamp(System.currentTimeMillis());
		// this.operateTime = new
		// Timestamp(DateUtils.getBusinessDate("0001").getTime());
	}

	/** minimal constructor */
	public WriteoffsHis(String caseId) {
		this.caseId = caseId;
		// this.operateTime = new Timestamp(System.currentTimeMillis());
		this.operateTime = new Timestamp(DateUtils.getBusinessDate("0001").getTime());
	}

	/** full constructor */
	public WriteoffsHis(String caseId, String contractno, Double packagePrincipal, Double packageInterest, Double packageCharge, Double wcsInterest, Double wcsCharge,
			Long contractId, String operateUserid, String operateFlag, String waiveoffId, Timestamp operateTime) {
		this.caseId = caseId;
		this.contractno = contractno;
		this.packagePrincipal = packagePrincipal;
		this.packageInterest = packageInterest;
		this.packageCharge = packageCharge;
		this.wcsInterest = wcsInterest;
		this.wcsCharge = wcsCharge;
		this.contractId = contractId;
		this.operateUserid = operateUserid;
		this.operateFlag = operateFlag;
		this.waiveoffId = waiveoffId;
		this.operateTime = operateTime;

		// this.operateTime = new Timestamp(System.currentTimeMillis());
		this.operateTime = new Timestamp(DateUtils.getBusinessDate("0001").getTime());
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getContractno() {
		return this.contractno;
	}

	public void setContractno(String contractno) {
		this.contractno = contractno;
	}

	public Double getPackagePrincipal() {
		return this.packagePrincipal;
	}

	public void setPackagePrincipal(Double packagePrincipal) {
		this.packagePrincipal = packagePrincipal;
	}

	public Double getPackageInterest() {
		return this.packageInterest;
	}

	public void setPackageInterest(Double packageInterest) {
		this.packageInterest = packageInterest;
	}

	public Double getPackageCharge() {
		return this.packageCharge;
	}

	public void setPackageCharge(Double packageCharge) {
		this.packageCharge = packageCharge;
	}

	public Double getWcsInterest() {
		return this.wcsInterest;
	}

	public void setWcsInterest(Double wcsInterest) {
		this.wcsInterest = wcsInterest;
	}

	public Double getWcsCharge() {
		return this.wcsCharge;
	}

	public void setWcsCharge(Double wcsCharge) {
		this.wcsCharge = wcsCharge;
	}

	public Long getContractId() {
		return this.contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}

	public String getOperateUserid() {
		return this.operateUserid;
	}

	public void setOperateUserid(String operateUserid) {
		this.operateUserid = operateUserid;
	}

	public String getOperateFlag() {
		return this.operateFlag;
	}

	public void setOperateFlag(String operateFlag) {
		this.operateFlag = operateFlag;
	}

	public String getWaiveoffId() {
		return this.waiveoffId;
	}

	public void setWaiveoffId(String waiveoffId) {
		this.waiveoffId = waiveoffId;
	}

	public Timestamp getOperateTime() {
		return this.operateTime;
	}

	public void setOperateTime(Timestamp operateTime) {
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

	public Timestamp getGobackTime() {
		return gobackTime;
	}

	public void setGobackTime(Timestamp gobackTime) {
		this.gobackTime = gobackTime;
	}

}