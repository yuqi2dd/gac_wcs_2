package net.atos.wcs.entity.reassignps;

import java.util.Date;

/**
 * PsReasignHistory entity. @author MyEclipse Persistence Tools
 */

public class PsReasignHistory implements java.io.Serializable {

	// Fields

	private String id;
	private String taskId;
	private String orgPs;
	private String reasignTo;
	private Date reasignTime;
	private String reasignBy;
	private Integer overdueDD; // ÓâÆÚÌìÊý
	private String operationType;

	// Constructors

	/** default constructor */
	public PsReasignHistory() {
	}

	/** full constructor */
	public PsReasignHistory(String taskId, String orgPs, String reasignTo,
			Date reasignTime, String reasignBy) {
		this.taskId = taskId;
		this.orgPs = orgPs;
		this.reasignTo = reasignTo;
		this.reasignTime = reasignTime;
		this.reasignBy = reasignBy;
	}

	// Property accessors

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTaskId() {
		return this.taskId;
	}

	public void setTaskId(String taskId) {
		this.taskId = taskId;
	}

	public String getOrgPs() {
		return this.orgPs;
	}

	public void setOrgPs(String orgPs) {
		this.orgPs = orgPs;
	}

	public String getReasignTo() {
		return this.reasignTo;
	}

	public void setReasignTo(String reasignTo) {
		this.reasignTo = reasignTo;
	}

	public Date getReasignTime() {
		return this.reasignTime;
	}

	public void setReasignTime(Date reasignTime) {
		this.reasignTime = reasignTime;
	}

	public String getReasignBy() {
		return this.reasignBy;
	}

	public void setReasignBy(String reasignBy) {
		this.reasignBy = reasignBy;
	}

	public Integer getOverdueDD() {
		return overdueDD;
	}

	public void setOverdueDD(Integer overdueDD) {
		this.overdueDD = overdueDD;
	}

	public String getOperationType() {
		return operationType;
	}

	public void setOperationType(String operationType) {
		this.operationType = operationType;
	}

}