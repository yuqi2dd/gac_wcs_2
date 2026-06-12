package net.atos.wcs.entity.phoneCollPerf;

import java.util.Date;

/**
 * PhoneCollPerformanceHisId entity. @author MyEclipse Persistence Tools
 */

public class PhoneCollPerformanceHis implements java.io.Serializable {

	// Fields

	private String recordId;
	private Date bizDate;
	private String userId;
	private String queueCount;
	private String overdueCount;
	private Double overdueAmt;
	private String newCountDay;
	private Double newAmtDay;
	private String firstInputCount;
	private Double firstInputAmt;
	private String handleCount;
	private Double handleAmt;
	private String recoverCount;
	private Double recoverAmt;
	private String partCount;
	private String earlyCount;
	private String restructureCount;
	private String ptpCount;
	private String noPtpCount;
	private String ptpCountDay;
	private String CreatePtpCountDay;

	// Constructors

	/** default constructor */
	public PhoneCollPerformanceHis() {
	}

	/** minimal constructor */
	public PhoneCollPerformanceHis(String recordId, Date bizDate) {
		this.recordId = recordId;
		this.bizDate = bizDate;
	}

	/** full constructor */
	public PhoneCollPerformanceHis(String recordId, Date bizDate,
			String userId, String queueCount, String overdueCount,
			Double overdueAmt, String newCountDay, Double newAmtDay,
			String firstInputCount, Double firstInputAmt, String handleCount,
			Double handleAmt, String recoverCount, Double recoverAmt,
			String partCount, String earlyCount, String restructureCount,
			String ptpCount, String noPtpCount, String ptpCountDay) {
		this.recordId = recordId;
		this.bizDate = bizDate;
		this.userId = userId;
		this.queueCount = queueCount;
		this.overdueCount = overdueCount;
		this.overdueAmt = overdueAmt;
		this.newCountDay = newCountDay;
		this.newAmtDay = newAmtDay;
		this.firstInputCount = firstInputCount;
		this.firstInputAmt = firstInputAmt;
		this.handleCount = handleCount;
		this.handleAmt = handleAmt;
		this.recoverCount = recoverCount;
		this.recoverAmt = recoverAmt;
		this.partCount = partCount;
		this.earlyCount = earlyCount;
		this.restructureCount = restructureCount;
		this.ptpCount = ptpCount;
		this.noPtpCount = noPtpCount;
		this.ptpCountDay = ptpCountDay;
	}

	// Property accessors

	public String getRecordId() {
		return this.recordId;
	}

	public void setRecordId(String recordId) {
		this.recordId = recordId;
	}

	public Date getBizDate() {
		return this.bizDate;
	}

	public void setBizDate(Date bizDate) {
		this.bizDate = bizDate;
	}

	public String getUserId() {
		return this.userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getQueueCount() {
		return this.queueCount;
	}

	public void setQueueCount(String queueCount) {
		this.queueCount = queueCount;
	}

	public String getOverdueCount() {
		return this.overdueCount;
	}

	public void setOverdueCount(String overdueCount) {
		this.overdueCount = overdueCount;
	}

	public Double getOverdueAmt() {
		return this.overdueAmt;
	}

	public void setOverdueAmt(Double overdueAmt) {
		this.overdueAmt = overdueAmt;
	}

	public String getNewCountDay() {
		return this.newCountDay;
	}

	public void setNewCountDay(String newCountDay) {
		this.newCountDay = newCountDay;
	}

	public Double getNewAmtDay() {
		return this.newAmtDay;
	}

	public void setNewAmtDay(Double newAmtDay) {
		this.newAmtDay = newAmtDay;
	}

	public String getFirstInputCount() {
		return this.firstInputCount;
	}

	public void setFirstInputCount(String firstInputCount) {
		this.firstInputCount = firstInputCount;
	}

	public Double getFirstInputAmt() {
		return this.firstInputAmt;
	}

	public void setFirstInputAmt(Double firstInputAmt) {
		this.firstInputAmt = firstInputAmt;
	}

	public String getHandleCount() {
		return this.handleCount;
	}

	public void setHandleCount(String handleCount) {
		this.handleCount = handleCount;
	}

	public Double getHandleAmt() {
		return this.handleAmt;
	}

	public void setHandleAmt(Double handleAmt) {
		this.handleAmt = handleAmt;
	}

	public String getRecoverCount() {
		return this.recoverCount;
	}

	public void setRecoverCount(String recoverCount) {
		this.recoverCount = recoverCount;
	}

	public Double getRecoverAmt() {
		return this.recoverAmt;
	}

	public void setRecoverAmt(Double recoverAmt) {
		this.recoverAmt = recoverAmt;
	}

	public String getPartCount() {
		return this.partCount;
	}

	public void setPartCount(String partCount) {
		this.partCount = partCount;
	}

	public String getEarlyCount() {
		return this.earlyCount;
	}

	public void setEarlyCount(String earlyCount) {
		this.earlyCount = earlyCount;
	}

	public String getRestructureCount() {
		return this.restructureCount;
	}

	public void setRestructureCount(String restructureCount) {
		this.restructureCount = restructureCount;
	}

	public String getPtpCount() {
		return this.ptpCount;
	}

	public void setPtpCount(String ptpCount) {
		this.ptpCount = ptpCount;
	}

	public String getNoPtpCount() {
		return this.noPtpCount;
	}

	public void setNoPtpCount(String noPtpCount) {
		this.noPtpCount = noPtpCount;
	}

	public String getPtpCountDay() {
		return this.ptpCountDay;
	}

	public void setPtpCountDay(String ptpCountDay) {
		this.ptpCountDay = ptpCountDay;
	}
	public String getCreatePtpCountDay() {
		return CreatePtpCountDay;
	}

	public void setCreatePtpCountDay(String createPtpDay) {
		CreatePtpCountDay = createPtpDay;
	}

}