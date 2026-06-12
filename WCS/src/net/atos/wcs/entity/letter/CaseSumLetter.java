package net.atos.wcs.entity.letter;

import java.util.Date;

/**
 * CaseSumLetterId entity. @author MyEclipse Persistence Tools
 */

public class CaseSumLetter implements java.io.Serializable {

	// Fields
	private String caseId;
	private Long contractId;
	private Long businessPartnerId;
	private String postalcode;
	private String address;
	private String contractno;
	private Double overdueamt;
	private Double financedamt;
	private String borrower;
	private String gender;
	private String coborrower;
	private String guatantor;
	private String installmentamt;
	private Date dueday;
	private Long overduePeriod;

	private String stateName;
	private String cityName;
	// Constructors

	/** default constructor */
	public CaseSumLetter() {
	}

	/** minimal constructor */
	public CaseSumLetter(String caseId) {
		this.caseId = caseId;
	}

	/** full constructor */
	public CaseSumLetter(String caseId, Long contractId,
			Long businessPartnerId, String postalcode, String address,
			String contractno, Double overdueamt, Double financedamt,
			String borrower, String gender, String coborrower,
			String guatantor, String installmentamt, Date dueday) {
		this.caseId = caseId;
		this.contractId = contractId;
		this.businessPartnerId = businessPartnerId;
		this.postalcode = postalcode;
		this.address = address;
		this.contractno = contractno;
		this.overdueamt = overdueamt;
		this.financedamt = financedamt;
		this.borrower = borrower;
		this.gender = gender;
		this.coborrower = coborrower;
		this.guatantor = guatantor;
		this.installmentamt = installmentamt;
		this.dueday = dueday;
	}

	// Property accessors

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public Long getContractId() {
		return this.contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}

	public Long getBusinessPartnerId() {
		return this.businessPartnerId;
	}

	public void setBusinessPartnerId(Long businessPartnerId) {
		this.businessPartnerId = businessPartnerId;
	}

	public String getPostalcode() {
		return this.postalcode;
	}

	public void setPostalcode(String postalcode) {
		this.postalcode = postalcode;
	}

	public String getAddress() {
		return this.address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getContractno() {
		return this.contractno;
	}

	public void setContractno(String contractno) {
		this.contractno = contractno;
	}

	public Double getOverdueamt() {
		return this.overdueamt;
	}

	public void setOverdueamt(Double overdueamt) {
		this.overdueamt = overdueamt;
	}

	public Double getFinancedamt() {
		return this.financedamt;
	}

	public void setFinancedamt(Double financedamt) {
		this.financedamt = financedamt;
	}

	public String getBorrower() {
		return this.borrower;
	}

	public void setBorrower(String borrower) {
		this.borrower = borrower;
	}

	public String getGender() {
		return this.gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public String getCoborrower() {
		return this.coborrower;
	}

	public void setCoborrower(String coborrower) {
		this.coborrower = coborrower;
	}

	public String getGuatantor() {
		return this.guatantor;
	}

	public void setGuatantor(String guatantor) {
		this.guatantor = guatantor;
	}

	public String getInstallmentamt() {
		return this.installmentamt;
	}

	public void setInstallmentamt(String installmentamt) {
		this.installmentamt = installmentamt;
	}

	public Date getDueday() {
		return this.dueday;
	}

	public void setDueday(Date dueday) {
		this.dueday = dueday;
	}

	public Long getOverduePeriod() {
		return overduePeriod;
	}

	public void setOverduePeriod(Long overduePeriod) {
		this.overduePeriod = overduePeriod;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof CaseSumLetter))
			return false;
		CaseSumLetter castOther = (CaseSumLetter) other;

		return ((this.getCaseId() == castOther.getCaseId()) || (this
				.getCaseId() != null && castOther.getCaseId() != null && this
				.getCaseId().equals(castOther.getCaseId())))
				&& ((this.getContractId() == castOther.getContractId()) || (this
						.getContractId() != null
						&& castOther.getContractId() != null && this
						.getContractId().equals(castOther.getContractId())))
				&& ((this.getBusinessPartnerId() == castOther
						.getBusinessPartnerId()) || (this
						.getBusinessPartnerId() != null
						&& castOther.getBusinessPartnerId() != null && this
						.getBusinessPartnerId().equals(
								castOther.getBusinessPartnerId())))
				&& ((this.getPostalcode() == castOther.getPostalcode()) || (this
						.getPostalcode() != null
						&& castOther.getPostalcode() != null && this
						.getPostalcode().equals(castOther.getPostalcode())))
				&& ((this.getAddress() == castOther.getAddress()) || (this
						.getAddress() != null && castOther.getAddress() != null && this
						.getAddress().equals(castOther.getAddress())))
				&& ((this.getContractno() == castOther.getContractno()) || (this
						.getContractno() != null
						&& castOther.getContractno() != null && this
						.getContractno().equals(castOther.getContractno())))
				&& ((this.getOverdueamt() == castOther.getOverdueamt()) || (this
						.getOverdueamt() != null
						&& castOther.getOverdueamt() != null && this
						.getOverdueamt().equals(castOther.getOverdueamt())))
				&& ((this.getFinancedamt() == castOther.getFinancedamt()) || (this
						.getFinancedamt() != null
						&& castOther.getFinancedamt() != null && this
						.getFinancedamt().equals(castOther.getFinancedamt())))
				&& ((this.getBorrower() == castOther.getBorrower()) || (this
						.getBorrower() != null
						&& castOther.getBorrower() != null && this
						.getBorrower().equals(castOther.getBorrower())))
				&& ((this.getGender() == castOther.getGender()) || (this
						.getGender() != null && castOther.getGender() != null && this
						.getGender().equals(castOther.getGender())))
				&& ((this.getCoborrower() == castOther.getCoborrower()) || (this
						.getCoborrower() != null
						&& castOther.getCoborrower() != null && this
						.getCoborrower().equals(castOther.getCoborrower())))
				&& ((this.getGuatantor() == castOther.getGuatantor()) || (this
						.getGuatantor() != null
						&& castOther.getGuatantor() != null && this
						.getGuatantor().equals(castOther.getGuatantor())))
				&& ((this.getInstallmentamt() == castOther.getInstallmentamt()) || (this
						.getInstallmentamt() != null
						&& castOther.getInstallmentamt() != null && this
						.getInstallmentamt().equals(
								castOther.getInstallmentamt())))
				&& ((this.getDueday() == castOther.getDueday()) || (this
						.getDueday() != null && castOther.getDueday() != null && this
						.getDueday().equals(castOther.getDueday())));
	}

	public String getStateName() {
		return stateName;
	}

	public void setStateName(String stateName) {
		this.stateName = stateName;
	}

	public String getCityName() {
		return cityName;
	}

	public void setCityName(String cityName) {
		this.cityName = cityName;
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result
				+ (getCaseId() == null ? 0 : this.getCaseId().hashCode());
		result = 37
				* result
				+ (getContractId() == null ? 0 : this.getContractId()
						.hashCode());
		result = 37
				* result
				+ (getBusinessPartnerId() == null ? 0 : this
						.getBusinessPartnerId().hashCode());
		result = 37
				* result
				+ (getPostalcode() == null ? 0 : this.getPostalcode()
						.hashCode());
		result = 37 * result
				+ (getAddress() == null ? 0 : this.getAddress().hashCode());
		result = 37
				* result
				+ (getContractno() == null ? 0 : this.getContractno()
						.hashCode());
		result = 37
				* result
				+ (getOverdueamt() == null ? 0 : this.getOverdueamt()
						.hashCode());
		result = 37
				* result
				+ (getFinancedamt() == null ? 0 : this.getFinancedamt()
						.hashCode());
		result = 37 * result
				+ (getBorrower() == null ? 0 : this.getBorrower().hashCode());
		result = 37 * result
				+ (getGender() == null ? 0 : this.getGender().hashCode());
		result = 37
				* result
				+ (getCoborrower() == null ? 0 : this.getCoborrower()
						.hashCode());
		result = 37 * result
				+ (getGuatantor() == null ? 0 : this.getGuatantor().hashCode());
		result = 37
				* result
				+ (getInstallmentamt() == null ? 0 : this.getInstallmentamt()
						.hashCode());
		result = 37 * result
				+ (getDueday() == null ? 0 : this.getDueday().hashCode());
		return result;
	}

}