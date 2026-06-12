package net.atos.wcs.entity.waiveOff;

import java.util.Date;

/**
 * CtWaiveOff entity. @author MyEclipse Persistence Tools
 */

public class CtWaiveOff implements java.io.Serializable {

	// Fields

	private String seq;
	private String caseTypeId;
	private String userType;
	private String positionId;
	private String isvalid;
	private Date createDt;
	private Double maxWaiveAmt;

	// Constructors

	/** default constructor */
	public CtWaiveOff() {
	}

	/** full constructor */
	public CtWaiveOff(String seq, String caseTypeId, String userType,
			String positionId, String isvalid, Date createDt,Double maxWaiveAmt) {
		this.seq = seq;
		this.caseTypeId = caseTypeId;
		this.userType = userType;
		this.positionId = positionId;
		this.isvalid = isvalid;
		this.createDt = createDt;
		this.maxWaiveAmt = maxWaiveAmt;
	}

	// Property accessors

	public String getSeq() {
		return this.seq;
	}

	public void setSeq(String seq) {
		this.seq = seq;
	}

	public String getCaseTypeId() {
		return this.caseTypeId;
	}

	public void setCaseTypeId(String caseTypeId) {
		this.caseTypeId = caseTypeId;
	}

	public String getUserType() {
		return this.userType;
	}

	public void setUserType(String userType) {
		this.userType = userType;
	}

	public String getPositionId() {
		return this.positionId;
	}

	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}

	public String getIsvalid() {
		return this.isvalid;
	}

	public void setIsvalid(String isvalid) {
		this.isvalid = isvalid;
	}

	public Date getCreateDt() {
		return this.createDt;
	}

	public void setCreateDt(Date createDt) {
		this.createDt = createDt;
	}

	public Double getMaxWaiveAmt() {
		return maxWaiveAmt;
	}

	public void setMaxWaiveAmt(Double maxWaiveAmt) {
		this.maxWaiveAmt = maxWaiveAmt;
	}
	

}