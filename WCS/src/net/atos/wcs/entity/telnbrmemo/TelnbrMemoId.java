package net.atos.wcs.entity.telnbrmemo;

import java.io.Serializable;

/**
 * TelnbrMemoId - 复合主键
 * BD_TELNBR_MEMO 表的复合主键类
 */
public class TelnbrMemoId implements Serializable {

	private Long contractId;
	private String telNbr;

	// Constructors

	/** default constructor */
	public TelnbrMemoId() {
	}

	/** full constructor */
	public TelnbrMemoId(Long contractId, String telNbr) {
		this.contractId = contractId;
		this.telNbr = telNbr;
	}

	// Property accessors

	public Long getContractId() {
		return this.contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}

	public String getTelNbr() {
		return this.telNbr;
	}

	public void setTelNbr(String telNbr) {
		this.telNbr = telNbr;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (other == null || !(other instanceof TelnbrMemoId)) {
			return false;
		}
		TelnbrMemoId castOther = (TelnbrMemoId) other;
		boolean contractIdEquals = (this.getContractId() == castOther.getContractId())
				|| (this.getContractId() != null && castOther.getContractId() != null
				&& this.getContractId().equals(castOther.getContractId()));
		boolean telNbrEquals = (this.getTelNbr() == castOther.getTelNbr())
				|| (this.getTelNbr() != null && castOther.getTelNbr() != null
				&& this.getTelNbr().equals(castOther.getTelNbr()));
		return contractIdEquals && telNbrEquals;
	}

	@Override
	public int hashCode() {
		int result = 17;
		result = 37 * result + (getContractId() == null ? 0 : getContractId().hashCode());
		result = 37 * result + (getTelNbr() == null ? 0 : getTelNbr().hashCode());
		return result;
	}
}

