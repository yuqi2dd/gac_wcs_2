package net.atos.wcs.entity.portfolio;

import java.util.Date;

/**
 * PortfolioFreq entity. @author MyEclipse Persistence Tools
 */

public class PortfolioFreq implements java.io.Serializable {

	// Fields

	private String caseTypeId;
	private Integer pflFreq;
	private Date updateTime;
	private String updateBy;

	// Constructors

	/** default constructor */
	public PortfolioFreq() {
	}

	/** minimal constructor */
	public PortfolioFreq(String caseTypeId) {
		this.caseTypeId = caseTypeId;
	}

	/** full constructor */
	public PortfolioFreq(String caseTypeId, Integer pflFreq, Date updateTime,
			String updateBy) {
		this.caseTypeId = caseTypeId;
		this.pflFreq = pflFreq;
		this.updateTime = updateTime;
		this.updateBy = updateBy;
	}

	// Property accessors

	public String getCaseTypeId() {
		return this.caseTypeId;
	}

	public void setCaseTypeId(String caseTypeId) {
		this.caseTypeId = caseTypeId;
	}

	public Integer getPflFreq() {
		return this.pflFreq;
	}

	public void setPflFreq(Integer pflFreq) {
		this.pflFreq = pflFreq;
	}

	public Date getUpdateTime() {
		return this.updateTime;
	}

	public void setUpdateTime(Date updateTime) {
		this.updateTime = updateTime;
	}

	public String getUpdateBy() {
		return this.updateBy;
	}

	public void setUpdateBy(String updateBy) {
		this.updateBy = updateBy;
	}

}