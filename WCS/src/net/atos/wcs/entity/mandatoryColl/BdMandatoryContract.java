package net.atos.wcs.entity.mandatoryColl;

import java.util.Date;

/**
 * BdMandatoryContract entity. @author MyEclipse Persistence Tools
 */
public class BdMandatoryContract  implements	java.io.Serializable {

	// Fields

	    private String id;
		private String contractNo;
		private Long contractId;
		private String stageTag;
		private String outTag;
		private Date inTime;
		private Date outTime;
		private String updateUser;
		private String inCase;
		private Date updateTime;
		private String unionCertificate;

		// Constructors

		/** default constructor */
		public BdMandatoryContract() {
		}

		/** full constructor */
		public BdMandatoryContract(String contractNo, Long contractId,
				String stageTag, String outTag, Date inTime, Date outTime,
				String updateUser, String inCase, Date updateTime) {
			this.contractNo = contractNo;
			this.contractId = contractId;
			this.stageTag = stageTag;
			this.outTag = outTag;
			this.inTime = inTime;
			this.outTime = outTime;
			this.updateUser = updateUser;
			this.inCase = inCase;
			this.updateTime = updateTime;
		}

		// Property accessors

		public String getContractNo() {
			return this.contractNo;
		}

		public void setContractNo(String contractNo) {
			this.contractNo = contractNo;
		}

		public Long getContractId() {
			return this.contractId;
		}

		public void setContractId(Long contractId) {
			this.contractId = contractId;
		}

		public String getStageTag() {
			return this.stageTag;
		}

		public void setStageTag(String stageTag) {
			this.stageTag = stageTag;
		}

		public String getOutTag() {
			return this.outTag;
		}

		public void setOutTag(String outTag) {
			this.outTag = outTag;
		}

		public Date getInTime() {
			return this.inTime;
		}

		public void setInTime(Date inTime) {
			this.inTime = inTime;
		}

		public Date getOutTime() {
			return this.outTime;
		}

		public void setOutTime(Date outTime) {
			this.outTime = outTime;
		}

		public String getUpdateUser() {
			return this.updateUser;
		}

		public void setUpdateUser(String updateUser) {
			this.updateUser = updateUser;
		}

		public String getInCase() {
			return this.inCase;
		}

		public void setInCase(String inCase) {
			this.inCase = inCase;
		}

		public Date getUpdateTime() {
			return this.updateTime;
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

		public String getId() {
			return id;
		}

		public void setId(String id) {
			this.id = id;
		}

	 
}
