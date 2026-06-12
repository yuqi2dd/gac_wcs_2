package net.atos.wcs.entity.portfolio;

import java.util.Date;

/**
 * OutsrcPortfolio entity. @author MyEclipse Persistence Tools
 */

public class OutsrcPortfolio implements java.io.Serializable {

	// Fields

	private OutsrcPortfolioId id;
	private String caseId;
	private Date portfolioTime;
	private String theAgent;
	private Date assignTime;
	private Date cfvTime;
	private Date checkTime;
	private Date ptpDueDate;
	private Double ptpAmount;
	private Long odDays;
	private Double odAmount;
	private Double retAmount;
	private Double retAmountSum;
	private String cfvAddrType;
	private String addrValid;
	private String metCustomer;
	private String sawCar;
	private String addrOfCar;
	private String statusOfCar;
	private String toReclaimCar;
	private Date reclaimCarDate;
	private String isFraud;
	private String nextAction;
	private String otherInfo;
	private Date updateTime;
	private String updateBy;

	// Constructors

	/** default constructor */
	public OutsrcPortfolio() {
	}

	/** minimal constructor */
	public OutsrcPortfolio(OutsrcPortfolioId id) {
		this.id = id;
	}

	/** full constructor */
	public OutsrcPortfolio(OutsrcPortfolioId id, String caseId,
			Date portfolioTime, String theAgent, Date assignTime, Date cfvTime,
			Date checkTime, Date ptpDueDate, Double ptpAmount, Long odDays,
			Double odAmount, Double retAmount, Double retAmountSum,
			String cfvAddrType, String addrValid, String metCustomer,
			String sawCar, String addrOfCar, String statusOfCar,
			String toReclaimCar, Date reclaimCarDate, String isFraud,
			String nextAction, String otherInfo, Date updateTime,
			String updateBy) {
		this.id = id;
		this.caseId = caseId;
		this.portfolioTime = portfolioTime;
		this.theAgent = theAgent;
		this.assignTime = assignTime;
		this.cfvTime = cfvTime;
		this.checkTime = checkTime;
		this.ptpDueDate = ptpDueDate;
		this.ptpAmount = ptpAmount;
		this.odDays = odDays;
		this.odAmount = odAmount;
		this.retAmount = retAmount;
		this.retAmountSum = retAmountSum;
		this.cfvAddrType = cfvAddrType;
		this.addrValid = addrValid;
		this.metCustomer = metCustomer;
		this.sawCar = sawCar;
		this.addrOfCar = addrOfCar;
		this.statusOfCar = statusOfCar;
		this.toReclaimCar = toReclaimCar;
		this.reclaimCarDate = reclaimCarDate;
		this.isFraud = isFraud;
		this.nextAction = nextAction;
		this.otherInfo = otherInfo;
		this.updateTime = updateTime;
		this.updateBy = updateBy;
	}

	// Property accessors

	public OutsrcPortfolioId getId() {
		return this.id;
	}

	public void setId(OutsrcPortfolioId id) {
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

	public Date getCfvTime() {
		return this.cfvTime;
	}

	public void setCfvTime(Date cfvTime) {
		this.cfvTime = cfvTime;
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

	public String getCfvAddrType() {
		return this.cfvAddrType;
	}

	public void setCfvAddrType(String cfvAddrType) {
		this.cfvAddrType = cfvAddrType;
	}

	public String getAddrValid() {
		return this.addrValid;
	}

	public void setAddrValid(String addrValid) {
		this.addrValid = addrValid;
	}

	public String getMetCustomer() {
		return this.metCustomer;
	}

	public void setMetCustomer(String metCustomer) {
		this.metCustomer = metCustomer;
	}

	public String getSawCar() {
		return this.sawCar;
	}

	public void setSawCar(String sawCar) {
		this.sawCar = sawCar;
	}

	public String getAddrOfCar() {
		return this.addrOfCar;
	}

	public void setAddrOfCar(String addrOfCar) {
		this.addrOfCar = addrOfCar;
	}

	public String getStatusOfCar() {
		return this.statusOfCar;
	}

	public void setStatusOfCar(String statusOfCar) {
		this.statusOfCar = statusOfCar;
	}

	public String getToReclaimCar() {
		return this.toReclaimCar;
	}

	public void setToReclaimCar(String toReclaimCar) {
		this.toReclaimCar = toReclaimCar;
	}

	public Date getReclaimCarDate() {
		return this.reclaimCarDate;
	}

	public void setReclaimCarDate(Date reclaimCarDate) {
		this.reclaimCarDate = reclaimCarDate;
	}

	public String getIsFraud() {
		return this.isFraud;
	}

	public void setIsFraud(String isFraud) {
		this.isFraud = isFraud;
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