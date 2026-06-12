package net.atos.wcs.entity.sms;

/**
 * CaseSumSmsId entity. @author MyEclipse Persistence Tools
 */

public class CaseSumSms implements java.io.Serializable {

	// Fields

	private String caseId;
	private String businessPartnerNme;
	private Long contractId;
	private String genderSts;
	private Double totalOdAmt;
	private String contractNo;
	private String paymentDd;
	private String accountNbr;

	// Constructors

	/** default constructor */
	public CaseSumSms() {
	}

	/** minimal constructor */
	public CaseSumSms(String caseId) {
		this.caseId = caseId;
	}

	/** full constructor */
	public CaseSumSms(String caseId, String businessPartnerNme,
			String genderSts, Double totalOdAmt, String contractNo,
			String paymentDd) {
		this.caseId = caseId;
		this.businessPartnerNme = businessPartnerNme;
		this.genderSts = genderSts;
		this.totalOdAmt = totalOdAmt;
		this.contractNo = contractNo;
		this.paymentDd = paymentDd;
	}

	// Property accessors

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getBusinessPartnerNme() {
		return this.businessPartnerNme;
	}

	public void setBusinessPartnerNme(String businessPartnerNme) {
		this.businessPartnerNme = businessPartnerNme;
	}
	
	public Long getContractId() {
		return contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}

	public String getGenderSts() {
		return this.genderSts;
	}

	public void setGenderSts(String genderSts) {
		this.genderSts = genderSts;
	}

	public Double getTotalOdAmt() {
		return this.totalOdAmt;
	}

	public void setTotalOdAmt(Double totalOdAmt) {
		this.totalOdAmt = totalOdAmt;
	}

	public String getContractNo() {
		return this.contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public String getPaymentDd() {
		return this.paymentDd;
	}

	public void setPaymentDd(String paymentDd) {
		this.paymentDd = paymentDd;
	}
	
	public String getAccountNbr() {
		return accountNbr;
	}

	public void setAccountNbr(String accountNbr) {
		this.accountNbr = accountNbr;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof CaseSumSms))
			return false;
		CaseSumSms castOther = (CaseSumSms) other;

		return ((this.getCaseId() == castOther.getCaseId()) || (this
				.getCaseId() != null && castOther.getCaseId() != null && this
				.getCaseId().equals(castOther.getCaseId())))
				&& ((this.getBusinessPartnerNme() == castOther
						.getBusinessPartnerNme()) || (this
						.getBusinessPartnerNme() != null
						&& castOther.getBusinessPartnerNme() != null && this
						.getBusinessPartnerNme().equals(
								castOther.getBusinessPartnerNme())))
				&& ((this.getGenderSts() == castOther.getGenderSts()) || (this
						.getGenderSts() != null
						&& castOther.getGenderSts() != null && this
						.getGenderSts().equals(castOther.getGenderSts())))
				&& ((this.getTotalOdAmt() == castOther.getTotalOdAmt()) || (this
						.getTotalOdAmt() != null
						&& castOther.getTotalOdAmt() != null && this
						.getTotalOdAmt().equals(castOther.getTotalOdAmt())))
				&& ((this.getContractNo() == castOther.getContractNo()) || (this
						.getContractNo() != null
						&& castOther.getContractNo() != null && this
						.getContractNo().equals(castOther.getContractNo())))
				&& ((this.getPaymentDd() == castOther.getPaymentDd()) || (this
						.getPaymentDd() != null
						&& castOther.getPaymentDd() != null && this
						.getPaymentDd().equals(castOther.getPaymentDd())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result
				+ (getCaseId() == null ? 0 : this.getCaseId().hashCode());
		result = 37
				* result
				+ (getBusinessPartnerNme() == null ? 0 : this
						.getBusinessPartnerNme().hashCode());
		result = 37 * result
				+ (getGenderSts() == null ? 0 : this.getGenderSts().hashCode());
		result = 37
				* result
				+ (getTotalOdAmt() == null ? 0 : this.getTotalOdAmt()
						.hashCode());
		result = 37
				* result
				+ (getContractNo() == null ? 0 : this.getContractNo()
						.hashCode());
		result = 37 * result
				+ (getPaymentDd() == null ? 0 : this.getPaymentDd().hashCode());
		return result;
	}

}