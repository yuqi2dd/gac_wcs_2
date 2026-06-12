package net.atos.wcs.entity.portfolio;

import java.util.Date;

/**
 * LitigPortfolio entity. @author MyEclipse Persistence Tools
 */

public class LitigPortfolio implements java.io.Serializable {

	// Fields

	private LitigPortfolioId id;
	private String caseId;
	private Date portfolioTime;
	private String theAgent;
	private Date assignTime;
	private Date checkTime;
	private Date ptpDueDate;
	private Double ptpAmount;
	private Long odDays;
	private Double odAmount;
	private Double retAmount;
	private Double retAmountSum;
	private String litigFileSubmitted;
	private String litigRegistered;
	private String courtSessionOpened;
	private String litigAdjudicated;
	private Date litigAdjuTime;
	private String exeFileSubmitted;
	private String executionRegistered;
	private String excecutionAdjudicated;
	private String otherItems;
	private String communicationInfo;
	private String nextAction;
	private String otherInfo;
	private Date updateTime;
	private String updateBy;

	// Constructors

	/** default constructor */
	public LitigPortfolio() {
	}

	/** minimal constructor */
	public LitigPortfolio(LitigPortfolioId id) {
		this.id = id;
	}

	/** full constructor */
	public LitigPortfolio(LitigPortfolioId id, String caseId,
			Date portfolioTime, String theAgent, Date assignTime,
			Date checkTime, Date ptpDueDate, Double ptpAmount, Long odDays,
			Double odAmount, Double retAmount, Double retAmountSum,
			String litigFileSubmitted, String litigRegistered,
			String courtSessionOpened, String litigAdjudicated,
			Date litigAdjuTime, String exeFileSubmitted,
			String executionRegistered, String excecutionAdjudicated,
			String otherItems, String communicationInfo, String nextAction,
			String otherInfo, Date updateTime, String updateBy) {
		this.id = id;
		this.caseId = caseId;
		this.portfolioTime = portfolioTime;
		this.theAgent = theAgent;
		this.assignTime = assignTime;
		this.checkTime = checkTime;
		this.ptpDueDate = ptpDueDate;
		this.ptpAmount = ptpAmount;
		this.odDays = odDays;
		this.odAmount = odAmount;
		this.retAmount = retAmount;
		this.retAmountSum = retAmountSum;
		this.litigFileSubmitted = litigFileSubmitted;
		this.litigRegistered = litigRegistered;
		this.courtSessionOpened = courtSessionOpened;
		this.litigAdjudicated = litigAdjudicated;
		this.litigAdjuTime = litigAdjuTime;
		this.exeFileSubmitted = exeFileSubmitted;
		this.executionRegistered = executionRegistered;
		this.excecutionAdjudicated = excecutionAdjudicated;
		this.otherItems = otherItems;
		this.communicationInfo = communicationInfo;
		this.nextAction = nextAction;
		this.otherInfo = otherInfo;
		this.updateTime = updateTime;
		this.updateBy = updateBy;
	}

	// Property accessors

	public LitigPortfolioId getId() {
		return this.id;
	}

	public void setId(LitigPortfolioId id) {
		this.id = id;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public Date getPortfolioTime() {
		return this.portfolioTime;
	}

	public void setPortfolioTime(Date portfolioTime) {
		this.portfolioTime = portfolioTime;
	}

	public String getTheAgent() {
		return this.theAgent;
	}

	public void setTheAgent(String theAgent) {
		this.theAgent = theAgent;
	}

	public Date getAssignTime() {
		return this.assignTime;
	}

	public void setAssignTime(Date assignTime) {
		this.assignTime = assignTime;
	}

	public Date getCheckTime() {
		return this.checkTime;
	}

	public void setCheckTime(Date checkTime) {
		this.checkTime = checkTime;
	}

	public Date getPtpDueDate() {
		return this.ptpDueDate;
	}

	public void setPtpDueDate(Date ptpDueDate) {
		this.ptpDueDate = ptpDueDate;
	}

	public Double getPtpAmount() {
		return this.ptpAmount;
	}

	public void setPtpAmount(Double ptpAmount) {
		this.ptpAmount = ptpAmount;
	}

	public Long getOdDays() {
		return this.odDays;
	}

	public void setOdDays(Long odDays) {
		this.odDays = odDays;
	}

	public Double getOdAmount() {
		return this.odAmount;
	}

	public void setOdAmount(Double odAmount) {
		this.odAmount = odAmount;
	}

	public Double getRetAmount() {
		return this.retAmount;
	}

	public void setRetAmount(Double retAmount) {
		this.retAmount = retAmount;
	}

	public Double getRetAmountSum() {
		return this.retAmountSum;
	}

	public void setRetAmountSum(Double retAmountSum) {
		this.retAmountSum = retAmountSum;
	}

	public String getLitigFileSubmitted() {
		return this.litigFileSubmitted;
	}

	public void setLitigFileSubmitted(String litigFileSubmitted) {
		this.litigFileSubmitted = litigFileSubmitted;
	}

	public String getLitigRegistered() {
		return this.litigRegistered;
	}

	public void setLitigRegistered(String litigRegistered) {
		this.litigRegistered = litigRegistered;
	}

	public String getCourtSessionOpened() {
		return this.courtSessionOpened;
	}

	public void setCourtSessionOpened(String courtSessionOpened) {
		this.courtSessionOpened = courtSessionOpened;
	}

	public String getLitigAdjudicated() {
		return this.litigAdjudicated;
	}

	public void setLitigAdjudicated(String litigAdjudicated) {
		this.litigAdjudicated = litigAdjudicated;
	}

	public Date getLitigAdjuTime() {
		return this.litigAdjuTime;
	}

	public void setLitigAdjuTime(Date litigAdjuTime) {
		this.litigAdjuTime = litigAdjuTime;
	}

	public String getExeFileSubmitted() {
		return this.exeFileSubmitted;
	}

	public void setExeFileSubmitted(String exeFileSubmitted) {
		this.exeFileSubmitted = exeFileSubmitted;
	}

	public String getExecutionRegistered() {
		return this.executionRegistered;
	}

	public void setExecutionRegistered(String executionRegistered) {
		this.executionRegistered = executionRegistered;
	}

	public String getExcecutionAdjudicated() {
		return this.excecutionAdjudicated;
	}

	public void setExcecutionAdjudicated(String excecutionAdjudicated) {
		this.excecutionAdjudicated = excecutionAdjudicated;
	}

	public String getOtherItems() {
		return this.otherItems;
	}

	public void setOtherItems(String otherItems) {
		this.otherItems = otherItems;
	}

	public String getCommunicationInfo() {
		return this.communicationInfo;
	}

	public void setCommunicationInfo(String communicationInfo) {
		this.communicationInfo = communicationInfo;
	}

	public String getNextAction() {
		return this.nextAction;
	}

	public void setNextAction(String nextAction) {
		this.nextAction = nextAction;
	}

	public String getOtherInfo() {
		return this.otherInfo;
	}

	public void setOtherInfo(String otherInfo) {
		this.otherInfo = otherInfo;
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