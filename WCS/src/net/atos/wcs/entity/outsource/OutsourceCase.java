package net.atos.wcs.entity.outsource;

import java.util.Date;

import workbench.core.db.SQL;
import workbench.core.ext.hibernate.HibernateTemplateEx;
import net.atos.wcs.agent.AbstractAgentCase;

/**
 * PmOutsourceCase entity. @author MyEclipse Persistence Tools
 */

public class OutsourceCase extends AbstractAgentCase implements java.io.Serializable {

	private String id;
	// Fields
	private Integer outsourceTimes;
	private String hand;
	private Date dueDate;
	private Date placDate;
	private java.math.BigDecimal placAmount;
	private String placType;
	private String status;
	private Integer sustainedDays;
	private String lastAssignedAgentCode;
	private String agentCode;
	private String taskCategoryId;
	private String delayFlag;
	private Integer assignOverdueDD;
	private String  assignPerson;
	private Date sysPlacDate;
	private String assignM2RiskLevel;    // 派案时M2风险等级
	private java.math.BigDecimal assignEtAmt; // 派案时结清金额

	// Constructors

    public String getAssignPerson() {
		return assignPerson;
	}

	public void setAssignPerson(String assignPerson) {
		this.assignPerson = assignPerson;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDelayFlag() {
		return delayFlag;
	}

	public void setDelayFlag(String delayFlag) {
		this.delayFlag = delayFlag;
	}

	public String getTaskCategoryId() {
		return taskCategoryId;
	}

	public void setTaskCategoryId(String taskCategoryId) {
		this.taskCategoryId = taskCategoryId;
	}

	/** default constructor */
	public OutsourceCase() {
	}

	// Property accessors

	public Integer getOutsourceTimes() {
		return this.outsourceTimes;
	}

	public void setOutsourceTimes(Integer outsourceTimes) {
		this.outsourceTimes = outsourceTimes;
	}

	public String getHand() {
		return this.hand;
	}

	public void setHand(String hand) {
		this.hand = hand;
	}

	public Date getDueDate() {
		return this.dueDate;
	}

	public void setDueDate(Date dueDate) {
		this.dueDate = dueDate;
	}

	public Date getPlacDate() {
		return this.placDate;
	}

	public void setPlacDate(Date placDate) {
		this.placDate = placDate;
	}

	public java.math.BigDecimal getPlacAmount() {
		return this.placAmount;
	}

	public void setPlacAmount(java.math.BigDecimal placAmount) {
		this.placAmount = placAmount;
	}

	public String getPlacType() {
		return this.placType;
	}

	public void setPlacType(String placType) {
		this.placType = placType;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Integer getSustainedDays() {
		return this.sustainedDays;
	}

	public void setSustainedDays(Integer sustainedDays) {
		this.sustainedDays = sustainedDays;
	}

	public String getLastAssignedAgentCode() {
		return lastAssignedAgentCode;
	}

	public void setLastAssignedAgentCode(String lastAssignedAgentCode) {
		this.lastAssignedAgentCode = lastAssignedAgentCode;
	}

	public String getAgentCode() {
		return agentCode;
	}

	public void setAgentCode(String agentCode) {
		this.agentCode = agentCode;
	}
	public Integer getAssignOverdueDD() {
		return assignOverdueDD;
	}

	public void setAssignOverdueDD(Integer overdueDD) {
		this.assignOverdueDD = overdueDD;
	}

	public int getAssignFlag(){
		SQL sql = SQL.begin().sql("select count(*) from OutsourceCase pc where pc.caseId = ? and pc.status = 'A'",this.getCaseId()).end();
		return HibernateTemplateEx.getInstance().findInt(sql, 0);
	}

	public Date getSysPlacDate() {
		return this.sysPlacDate;
	}

	public void setSysPlacDate(Date sysPlacDate) {
		this.sysPlacDate = sysPlacDate;
	}

	public String getAssignM2RiskLevel() {
		return assignM2RiskLevel;
	}

	public void setAssignM2RiskLevel(String assignM2RiskLevel) {
		this.assignM2RiskLevel = assignM2RiskLevel;
	}

	public java.math.BigDecimal getAssignEtAmt() {
		return assignEtAmt;
	}

	public void setAssignEtAmt(java.math.BigDecimal assignEtAmt) {
		this.assignEtAmt = assignEtAmt;
	}
}