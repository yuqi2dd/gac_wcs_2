package net.atos.wcs.entity.litiga;

import java.util.Date;

/**
 * AbstractPmLitigaHistoryId entity provides the base persistence definition of
 * the PmLitigaHistoryId entity. @author MyEclipse Persistence Tools
 */

public class LitigaHistory implements java.io.Serializable {

	// Fields
	private String Id;
	private String caseId;
	public String getCaseId() {
		return caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	private String pramId;
	private Date updateTime;

	// Constructors

	/** default constructor */
	public LitigaHistory() {
	}

	/** full constructor */
	public LitigaHistory(String pramId, Date updateTime) {
		this.pramId = pramId;
		this.updateTime = updateTime;
	}

	// Property accessors
	
	public String getId() {
		return Id;
	}

	public void setId(String id) {
		Id = id;
	}

	public String getPramId() {
		return this.pramId;
	}

	public void setPramId(String pramId) {
		this.pramId = pramId;
	}

	public Date getUpdateTime() {
		return this.updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}


}