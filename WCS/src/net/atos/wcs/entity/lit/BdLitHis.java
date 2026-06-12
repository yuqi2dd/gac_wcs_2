package net.atos.wcs.entity.lit;

/**
 * BdLitHisId entity. @author MyEclipse Persistence Tools
 */

public class BdLitHis implements java.io.Serializable {

	// Fields

	private String id;
	private String orderSeq;
	private String outsourcingDate;
	private String contractNo;
	private String applicationNo;
	private String customerName;
	private String courtInstitution;
	private String outsourcingFirms;
	private String firmsFollowStatus;
	private String caseStatus;
	private String terDate;
	private String arbitrationTime;
	private String registrationDate;
	private String oneCaseNo;
	private String firstTimeLitfeesTime;
	private String preLitfeesAmt;
	private String payCourtCostsTime;
	private String payCourtCosts;
	private String arbitrationMediationDate;
	private String applicationDate;
	private String executeCaseNo;
	private String executeCourt;
	private String remark;

	// Constructors

	/** default constructor */
	public BdLitHis() {
	}

	/** full constructor */
	public BdLitHis(String id, String orderSeq, String outsourcingDate,
			String contractNo, String applicationNo, String customerName,
			String courtInstitution, String outsourcingFirms,
			String firmsFollowStatus, String caseStatus, String terDate,
			String arbitrationTime, String registrationDate, String oneCaseNo,
			String firstTimeLitfeesTime, String preLitfeesAmt,
			String payCourtCostsTime, String payCourtCosts,
			String arbitrationMediationDate, String applicationDate,
			String executeCaseNo, String executeCourt, String remark) {
		this.id = id;
		this.orderSeq = orderSeq;
		this.outsourcingDate = outsourcingDate;
		this.contractNo = contractNo;
		this.applicationNo = applicationNo;
		this.customerName = customerName;
		this.courtInstitution = courtInstitution;
		this.outsourcingFirms = outsourcingFirms;
		this.firmsFollowStatus = firmsFollowStatus;
		this.caseStatus = caseStatus;
		this.terDate = terDate;
		this.arbitrationTime = arbitrationTime;
		this.registrationDate = registrationDate;
		this.oneCaseNo = oneCaseNo;
		this.firstTimeLitfeesTime = firstTimeLitfeesTime;
		this.preLitfeesAmt = preLitfeesAmt;
		this.payCourtCostsTime = payCourtCostsTime;
		this.payCourtCosts = payCourtCosts;
		this.arbitrationMediationDate = arbitrationMediationDate;
		this.applicationDate = applicationDate;
		this.executeCaseNo = executeCaseNo;
		this.executeCourt = executeCourt;
		this.remark = remark;
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getOrderSeq() {
		return this.orderSeq;
	}

	public void setOrderSeq(String orderSeq) {
		this.orderSeq = orderSeq;
	}

	public String getOutsourcingDate() {
		return this.outsourcingDate;
	}

	public void setOutsourcingDate(String outsourcingDate) {
		this.outsourcingDate = outsourcingDate;
	}

	public String getContractNo() {
		return this.contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public String getApplicationNo() {
		return this.applicationNo;
	}

	public void setApplicationNo(String applicationNo) {
		this.applicationNo = applicationNo;
	}

	public String getCustomerName() {
		return this.customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getCourtInstitution() {
		return this.courtInstitution;
	}

	public void setCourtInstitution(String courtInstitution) {
		this.courtInstitution = courtInstitution;
	}

	public String getOutsourcingFirms() {
		return this.outsourcingFirms;
	}

	public void setOutsourcingFirms(String outsourcingFirms) {
		this.outsourcingFirms = outsourcingFirms;
	}

	public String getFirmsFollowStatus() {
		return this.firmsFollowStatus;
	}

	public void setFirmsFollowStatus(String firmsFollowStatus) {
		this.firmsFollowStatus = firmsFollowStatus;
	}

	public String getCaseStatus() {
		return this.caseStatus;
	}

	public void setCaseStatus(String caseStatus) {
		this.caseStatus = caseStatus;
	}

	public String getTerDate() {
		return this.terDate;
	}

	public void setTerDate(String terDate) {
		this.terDate = terDate;
	}

	public String getArbitrationTime() {
		return this.arbitrationTime;
	}

	public void setArbitrationTime(String arbitrationTime) {
		this.arbitrationTime = arbitrationTime;
	}

	public String getRegistrationDate() {
		return this.registrationDate;
	}

	public void setRegistrationDate(String registrationDate) {
		this.registrationDate = registrationDate;
	}

	public String getOneCaseNo() {
		return this.oneCaseNo;
	}

	public void setOneCaseNo(String oneCaseNo) {
		this.oneCaseNo = oneCaseNo;
	}

	public String getFirstTimeLitfeesTime() {
		return this.firstTimeLitfeesTime;
	}

	public void setFirstTimeLitfeesTime(String firstTimeLitfeesTime) {
		this.firstTimeLitfeesTime = firstTimeLitfeesTime;
	}

	public String getPreLitfeesAmt() {
		return this.preLitfeesAmt;
	}

	public void setPreLitfeesAmt(String preLitfeesAmt) {
		this.preLitfeesAmt = preLitfeesAmt;
	}

	public String getPayCourtCostsTime() {
		return this.payCourtCostsTime;
	}

	public void setPayCourtCostsTime(String payCourtCostsTime) {
		this.payCourtCostsTime = payCourtCostsTime;
	}

	public String getPayCourtCosts() {
		return this.payCourtCosts;
	}

	public void setPayCourtCosts(String payCourtCosts) {
		this.payCourtCosts = payCourtCosts;
	}

	public String getArbitrationMediationDate() {
		return this.arbitrationMediationDate;
	}

	public void setArbitrationMediationDate(String arbitrationMediationDate) {
		this.arbitrationMediationDate = arbitrationMediationDate;
	}

	public String getApplicationDate() {
		return this.applicationDate;
	}

	public void setApplicationDate(String applicationDate) {
		this.applicationDate = applicationDate;
	}

	public String getExecuteCaseNo() {
		return this.executeCaseNo;
	}

	public void setExecuteCaseNo(String executeCaseNo) {
		this.executeCaseNo = executeCaseNo;
	}

	public String getExecuteCourt() {
		return this.executeCourt;
	}

	public void setExecuteCourt(String executeCourt) {
		this.executeCourt = executeCourt;
	}

	public String getRemark() {
		return this.remark;
	}

	public void setRemark(String remark) {
		this.remark = remark;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof BdLitHis))
			return false;
		BdLitHis castOther = (BdLitHis) other;

		return ((this.getId() == castOther.getId()) || (this.getId() != null
				&& castOther.getId() != null && this.getId().equals(
				castOther.getId())))
				&& ((this.getOrderSeq() == castOther.getOrderSeq()) || (this
						.getOrderSeq() != null
						&& castOther.getOrderSeq() != null && this
						.getOrderSeq().equals(castOther.getOrderSeq())))
				&& ((this.getOutsourcingDate() == castOther
						.getOutsourcingDate()) || (this.getOutsourcingDate() != null
						&& castOther.getOutsourcingDate() != null && this
						.getOutsourcingDate().equals(
								castOther.getOutsourcingDate())))
				&& ((this.getContractNo() == castOther.getContractNo()) || (this
						.getContractNo() != null
						&& castOther.getContractNo() != null && this
						.getContractNo().equals(castOther.getContractNo())))
				&& ((this.getApplicationNo() == castOther.getApplicationNo()) || (this
						.getApplicationNo() != null
						&& castOther.getApplicationNo() != null && this
						.getApplicationNo()
						.equals(castOther.getApplicationNo())))
				&& ((this.getCustomerName() == castOther.getCustomerName()) || (this
						.getCustomerName() != null
						&& castOther.getCustomerName() != null && this
						.getCustomerName().equals(castOther.getCustomerName())))
				&& ((this.getCourtInstitution() == castOther
						.getCourtInstitution()) || (this.getCourtInstitution() != null
						&& castOther.getCourtInstitution() != null && this
						.getCourtInstitution().equals(
								castOther.getCourtInstitution())))
				&& ((this.getOutsourcingFirms() == castOther
						.getOutsourcingFirms()) || (this.getOutsourcingFirms() != null
						&& castOther.getOutsourcingFirms() != null && this
						.getOutsourcingFirms().equals(
								castOther.getOutsourcingFirms())))
				&& ((this.getFirmsFollowStatus() == castOther
						.getFirmsFollowStatus()) || (this
						.getFirmsFollowStatus() != null
						&& castOther.getFirmsFollowStatus() != null && this
						.getFirmsFollowStatus().equals(
								castOther.getFirmsFollowStatus())))
				&& ((this.getCaseStatus() == castOther.getCaseStatus()) || (this
						.getCaseStatus() != null
						&& castOther.getCaseStatus() != null && this
						.getCaseStatus().equals(castOther.getCaseStatus())))
				&& ((this.getTerDate() == castOther.getTerDate()) || (this
						.getTerDate() != null && castOther.getTerDate() != null && this
						.getTerDate().equals(castOther.getTerDate())))
				&& ((this.getArbitrationTime() == castOther
						.getArbitrationTime()) || (this.getArbitrationTime() != null
						&& castOther.getArbitrationTime() != null && this
						.getArbitrationTime().equals(
								castOther.getArbitrationTime())))
				&& ((this.getRegistrationDate() == castOther
						.getRegistrationDate()) || (this.getRegistrationDate() != null
						&& castOther.getRegistrationDate() != null && this
						.getRegistrationDate().equals(
								castOther.getRegistrationDate())))
				&& ((this.getOneCaseNo() == castOther.getOneCaseNo()) || (this
						.getOneCaseNo() != null
						&& castOther.getOneCaseNo() != null && this
						.getOneCaseNo().equals(castOther.getOneCaseNo())))
				&& ((this.getFirstTimeLitfeesTime() == castOther
						.getFirstTimeLitfeesTime()) || (this
						.getFirstTimeLitfeesTime() != null
						&& castOther.getFirstTimeLitfeesTime() != null && this
						.getFirstTimeLitfeesTime().equals(
								castOther.getFirstTimeLitfeesTime())))
				&& ((this.getPreLitfeesAmt() == castOther.getPreLitfeesAmt()) || (this
						.getPreLitfeesAmt() != null
						&& castOther.getPreLitfeesAmt() != null && this
						.getPreLitfeesAmt()
						.equals(castOther.getPreLitfeesAmt())))
				&& ((this.getPayCourtCostsTime() == castOther
						.getPayCourtCostsTime()) || (this
						.getPayCourtCostsTime() != null
						&& castOther.getPayCourtCostsTime() != null && this
						.getPayCourtCostsTime().equals(
								castOther.getPayCourtCostsTime())))
				&& ((this.getPayCourtCosts() == castOther.getPayCourtCosts()) || (this
						.getPayCourtCosts() != null
						&& castOther.getPayCourtCosts() != null && this
						.getPayCourtCosts()
						.equals(castOther.getPayCourtCosts())))
				&& ((this.getArbitrationMediationDate() == castOther
						.getArbitrationMediationDate()) || (this
						.getArbitrationMediationDate() != null
						&& castOther.getArbitrationMediationDate() != null && this
						.getArbitrationMediationDate().equals(
								castOther.getArbitrationMediationDate())))
				&& ((this.getApplicationDate() == castOther
						.getApplicationDate()) || (this.getApplicationDate() != null
						&& castOther.getApplicationDate() != null && this
						.getApplicationDate().equals(
								castOther.getApplicationDate())))
				&& ((this.getExecuteCaseNo() == castOther.getExecuteCaseNo()) || (this
						.getExecuteCaseNo() != null
						&& castOther.getExecuteCaseNo() != null && this
						.getExecuteCaseNo()
						.equals(castOther.getExecuteCaseNo())))
				&& ((this.getExecuteCourt() == castOther.getExecuteCourt()) || (this
						.getExecuteCourt() != null
						&& castOther.getExecuteCourt() != null && this
						.getExecuteCourt().equals(castOther.getExecuteCourt())))
				&& ((this.getRemark() == castOther.getRemark()) || (this
						.getRemark() != null && castOther.getRemark() != null && this
						.getRemark().equals(castOther.getRemark())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result + (getId() == null ? 0 : this.getId().hashCode());
		result = 37 * result
				+ (getOrderSeq() == null ? 0 : this.getOrderSeq().hashCode());
		result = 37
				* result
				+ (getOutsourcingDate() == null ? 0 : this.getOutsourcingDate()
						.hashCode());
		result = 37
				* result
				+ (getContractNo() == null ? 0 : this.getContractNo()
						.hashCode());
		result = 37
				* result
				+ (getApplicationNo() == null ? 0 : this.getApplicationNo()
						.hashCode());
		result = 37
				* result
				+ (getCustomerName() == null ? 0 : this.getCustomerName()
						.hashCode());
		result = 37
				* result
				+ (getCourtInstitution() == null ? 0 : this
						.getCourtInstitution().hashCode());
		result = 37
				* result
				+ (getOutsourcingFirms() == null ? 0 : this
						.getOutsourcingFirms().hashCode());
		result = 37
				* result
				+ (getFirmsFollowStatus() == null ? 0 : this
						.getFirmsFollowStatus().hashCode());
		result = 37
				* result
				+ (getCaseStatus() == null ? 0 : this.getCaseStatus()
						.hashCode());
		result = 37 * result
				+ (getTerDate() == null ? 0 : this.getTerDate().hashCode());
		result = 37
				* result
				+ (getArbitrationTime() == null ? 0 : this.getArbitrationTime()
						.hashCode());
		result = 37
				* result
				+ (getRegistrationDate() == null ? 0 : this
						.getRegistrationDate().hashCode());
		result = 37 * result
				+ (getOneCaseNo() == null ? 0 : this.getOneCaseNo().hashCode());
		result = 37
				* result
				+ (getFirstTimeLitfeesTime() == null ? 0 : this
						.getFirstTimeLitfeesTime().hashCode());
		result = 37
				* result
				+ (getPreLitfeesAmt() == null ? 0 : this.getPreLitfeesAmt()
						.hashCode());
		result = 37
				* result
				+ (getPayCourtCostsTime() == null ? 0 : this
						.getPayCourtCostsTime().hashCode());
		result = 37
				* result
				+ (getPayCourtCosts() == null ? 0 : this.getPayCourtCosts()
						.hashCode());
		result = 37
				* result
				+ (getArbitrationMediationDate() == null ? 0 : this
						.getArbitrationMediationDate().hashCode());
		result = 37
				* result
				+ (getApplicationDate() == null ? 0 : this.getApplicationDate()
						.hashCode());
		result = 37
				* result
				+ (getExecuteCaseNo() == null ? 0 : this.getExecuteCaseNo()
						.hashCode());
		result = 37
				* result
				+ (getExecuteCourt() == null ? 0 : this.getExecuteCourt()
						.hashCode());
		result = 37 * result
				+ (getRemark() == null ? 0 : this.getRemark().hashCode());
		return result;
	}

}