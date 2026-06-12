package net.atos.wcs.entity.sms;

import java.util.Date;

/**
 * DbSmsletterTmpId entity. @author MyEclipse Persistence Tools
 */

public class DbSmsletterTmp implements java.io.Serializable {

	// Fields
	private Long id;
	private String caseId;
	private Long businessPartnerId;
	private Long contractId;		//ºÏÍ¬ID
	private String contentTemplateId;
	private String contentTemplateDocument;
	private String tmptype;
	private Date updatetime;

	// Constructors

	/** default constructor */
	public DbSmsletterTmp() {
	}

	/** minimal constructor */
	public DbSmsletterTmp(String caseId) {
		this.caseId = caseId;
	}

	/** full constructor */
	public DbSmsletterTmp(String caseId, Long businessPartnerId,
			String contentTemplateId, String contentTemplateDocument,
			String tmptype, Date updatetime) {
		this.caseId = caseId;
		this.businessPartnerId = businessPartnerId;
		this.contentTemplateId = contentTemplateId;
		this.contentTemplateDocument = contentTemplateDocument;
		this.tmptype = tmptype;
		this.updatetime = updatetime;
	}

	// Property accessors

	public String getCaseId() {
		return this.caseId;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public Long getBusinessPartnerId() {
		return this.businessPartnerId;
	}

	public void setBusinessPartnerId(Long businessPartnerId) {
		this.businessPartnerId = businessPartnerId;
	}

	public Long getContractId() {
		return contractId;
	}

	public void setContractId(Long contractId) {
		this.contractId = contractId;
	}

	public String getContentTemplateId() {
		return this.contentTemplateId;
	}

	public void setContentTemplateId(String contentTemplateId) {
		this.contentTemplateId = contentTemplateId;
	}

	public String getContentTemplateDocument() {
		return this.contentTemplateDocument;
	}

	public void setContentTemplateDocument(String contentTemplateDocument) {
		this.contentTemplateDocument = contentTemplateDocument;
	}

	public String getTmptype() {
		return this.tmptype;
	}

	public void setTmptype(String tmptype) {
		this.tmptype = tmptype;
	}

	public Date getUpdatetime() {
		return this.updatetime;
	}

	public void setUpdatetime(Date updatetime) {
		this.updatetime = updatetime;
	}

	public boolean equals(Object other) {
		if ((this == other))
			return true;
		if ((other == null))
			return false;
		if (!(other instanceof DbSmsletterTmp))
			return false;
		DbSmsletterTmp castOther = (DbSmsletterTmp) other;

		return ((this.getCaseId() == castOther.getCaseId()) || (this
				.getCaseId() != null && castOther.getCaseId() != null && this
				.getCaseId().equals(castOther.getCaseId())))
				&& ((this.getBusinessPartnerId() == castOther
						.getBusinessPartnerId()) || (this
						.getBusinessPartnerId() != null
						&& castOther.getBusinessPartnerId() != null && this
						.getBusinessPartnerId().equals(
								castOther.getBusinessPartnerId())))
				&& ((this.getContentTemplateId() == castOther
						.getContentTemplateId()) || (this
						.getContentTemplateId() != null
						&& castOther.getContentTemplateId() != null && this
						.getContentTemplateId().equals(
								castOther.getContentTemplateId())))
				&& ((this.getContentTemplateDocument() == castOther
						.getContentTemplateDocument()) || (this
						.getContentTemplateDocument() != null
						&& castOther.getContentTemplateDocument() != null && this
						.getContentTemplateDocument().equals(
								castOther.getContentTemplateDocument())))
				&& ((this.getTmptype() == castOther.getTmptype()) || (this
						.getTmptype() != null && castOther.getTmptype() != null && this
						.getTmptype().equals(castOther.getTmptype())))
				&& ((this.getUpdatetime() == castOther.getUpdatetime()) || (this
						.getUpdatetime() != null
						&& castOther.getUpdatetime() != null && this
						.getUpdatetime().equals(castOther.getUpdatetime())));
	}

	public int hashCode() {
		int result = 17;

		result = 37 * result
				+ (getCaseId() == null ? 0 : this.getCaseId().hashCode());
		result = 37
				* result
				+ (getBusinessPartnerId() == null ? 0 : this
						.getBusinessPartnerId().hashCode());
		result = 37
				* result
				+ (getContentTemplateId() == null ? 0 : this
						.getContentTemplateId().hashCode());
		result = 37
				* result
				+ (getContentTemplateDocument() == null ? 0 : this
						.getContentTemplateDocument().hashCode());
		result = 37 * result
				+ (getTmptype() == null ? 0 : this.getTmptype().hashCode());
		result = 37
				* result
				+ (getUpdatetime() == null ? 0 : this.getUpdatetime()
						.hashCode());
		return result;
	}

}