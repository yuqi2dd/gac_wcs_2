package net.atos.wcs.entity.log;

import java.util.Date;

/**
 * MaintainHistory entity. @author MyEclipse Persistence Tools
 */

public class MaintainHistory implements java.io.Serializable {

	// Fields

	private String logId;
	private String modleType;
	private String operateType;
	private String operator;
	private Date operateTime;
	private String content;

	// Constructors

	/** full constructor */

	// Property accessors
	public String getLogId() {
		return this.logId;
	}

	public void setLogId(String logId) {
		this.logId = logId;
	}

	public String getModleType() {
		return this.modleType;
	}

	public void setModleType(String modleType) {
		this.modleType = modleType;
	}

	public String getOperateType() {
		return this.operateType;
	}

	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}

	public String getOperator() {
		return this.operator;
	}

	public void setOperator(String operator) {
		this.operator = operator;
	}

	public Date getOperateTime() {
		return this.operateTime;
	}

	public void setOperateTime(Date operateTime) {
		this.operateTime = operateTime;
	}

	public String getContent() {
		return this.content;
	}

	public void setContent(String content) {
		this.content = content;
	}

}