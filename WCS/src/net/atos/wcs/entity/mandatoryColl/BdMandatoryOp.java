package net.atos.wcs.entity.mandatoryColl;

import java.util.Date;

/**
 * BdMandatoryOp entity. @author MyEclipse Persistence Tools
 */
public class BdMandatoryOp  implements	java.io.Serializable {

	// Constructors

	// Fields

		private String seq;
		private Long contractId;
		private String contractNo;
		private String opType;
		private String tagCode;
		private String opUser;
		private Date opTime;
		private String unionCertificate;

		// Constructors

		/** default constructor */
		public BdMandatoryOp() {
		}

		/** full constructor */
		public BdMandatoryOp(String seq, Long contractId,
				String contractNo, String opType, String tagCode, String opUser,
				Date opTime) {
			this.seq = seq;
			this.contractId = contractId;
			this.contractNo = contractNo;
			this.opType = opType;
			this.tagCode = tagCode;
			this.opUser = opUser;
			this.opTime = opTime;
		}

		// Property accessors

		public String getSeq() {
			return this.seq;
		}

		public void setSeq(String seq) {
			this.seq = seq;
		}

		public Long getContractId() {
			return this.contractId;
		}

		public void setContractId(Long contractId) {
			this.contractId = contractId;
		}

		public String getContractNo() {
			return this.contractNo;
		}

		public void setContractNo(String contractNo) {
			this.contractNo = contractNo;
		}

		public String getOpType() {
			return this.opType;
		}

		public void setOpType(String opType) {
			this.opType = opType;
		}

		public String getTagCode() {
			return this.tagCode;
		}

		public void setTagCode(String tagCode) {
			this.tagCode = tagCode;
		}

		public String getOpUser() {
			return this.opUser;
		}

		public void setOpUser(String opUser) {
			this.opUser = opUser;
		}

		public Date getOpTime() {
			return this.opTime;
		}

		public void setOpTime(Date opTime) {
			this.opTime = opTime;
		}
		public String getUnionCertificate() {
			return unionCertificate;
		}

		public void setUnionCertificate(String unionCertificate) {
			this.unionCertificate = unionCertificate;
		}

		public boolean equals(Object other) {
			if ((this == other))
				return true;
			if ((other == null))
				return false;
			if (!(other instanceof BdMandatoryOp))
				return false;
			BdMandatoryOp castOther = (BdMandatoryOp) other;

			return ((this.getSeq() == castOther.getSeq()) || (this.getSeq() != null
					&& castOther.getSeq() != null && this.getSeq().equals(
					castOther.getSeq())))
					&& ((this.getContractId() == castOther.getContractId()) || (this
							.getContractId() != null
							&& castOther.getContractId() != null && this
							.getContractId().equals(castOther.getContractId())))
					&& ((this.getContractNo() == castOther.getContractNo()) || (this
							.getContractNo() != null
							&& castOther.getContractNo() != null && this
							.getContractNo().equals(castOther.getContractNo())))
					&& ((this.getOpType() == castOther.getOpType()) || (this
							.getOpType() != null && castOther.getOpType() != null && this
							.getOpType().equals(castOther.getOpType())))
					&& ((this.getTagCode() == castOther.getTagCode()) || (this
							.getTagCode() != null && castOther.getTagCode() != null && this
							.getTagCode().equals(castOther.getTagCode())))
					&& ((this.getOpUser() == castOther.getOpUser()) || (this
							.getOpUser() != null && castOther.getOpUser() != null && this
							.getOpUser().equals(castOther.getOpUser())))
					&& ((this.getOpTime() == castOther.getOpTime()) || (this
							.getOpTime() != null && castOther.getOpTime() != null && this
							.getOpTime().equals(castOther.getOpTime())));
		}

		public int hashCode() {
			int result = 17;

			result = 37 * result
					+ (getSeq() == null ? 0 : this.getSeq().hashCode());
			result = 37
					* result
					+ (getContractId() == null ? 0 : this.getContractId()
							.hashCode());
			result = 37
					* result
					+ (getContractNo() == null ? 0 : this.getContractNo()
							.hashCode());
			result = 37 * result
					+ (getOpType() == null ? 0 : this.getOpType().hashCode());
			result = 37 * result
					+ (getTagCode() == null ? 0 : this.getTagCode().hashCode());
			result = 37 * result
					+ (getOpUser() == null ? 0 : this.getOpUser().hashCode());
			result = 37 * result
					+ (getOpTime() == null ? 0 : this.getOpTime().hashCode());
			return result;
		}

}
