package workbench.app.cc.entities.hs;

import java.math.BigDecimal;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import workbench.app.cc.entities.generated.RemindCode;

public class CaseSumHS implements java.io.Serializable {

	private String caseId;				// 案件索引号
	private String updateFlag;			// 案件更新标志
	private Date updateDate;			// 案件更新日期
	private String isSatisfied;			// 案件满意标志
	private String userRemindCodeId;	// 案件提醒日期

	private String triadAcctId; 		// 策略主账户索引号
	private String collcAcctId; 		// 催收主账户索引号
	private String primAcctRsn; 		// 选择主账户原因

	private String platCardFlag; 		// 白金卡客户案件标志
	private String foreCurrFlag; 		// 纯外币账户案件标志
	private String smallAmtFlag; 		// 小金额账户案件标志
	private String todayRcFlag; 		// 当天有回退案件标志
	private String justFeeFlag;			// 纯费用账户案件标志
	private String corpCaseFlag;		// 是否公司卡案件标志
	private String ptpBroken = "N"; 	// 是否为违约案件，"Y"时表示为违约案件

	private BigDecimal totalAmountDue;	// 账户最低还款额汇总
	private BigDecimal currBalance;		// 账户余额汇总

	private String isTrdTtChanged; 		// 策略队列改变标志
	private Integer triadScenId; 		// 策略ScenarioID
	private Date triadLoadDate; 		// 策略更新日期
	private String triadTaskType; 		// 策略队列描述
	private Integer caseRuleScore;		// 策略外部评分

	private String acctEntityId; 		// 主账户索引号
	private String caseAcctbank;		// 主账户银行
	private String caseAcctnbr;			// 主账户号
	private String caseAcctcycdue;		// 主账户拖欠周期
	private String caseAcctblk; 		// 主账户限制交易代码
	private String caseAcctstat; 		// 主账户户口状态
	private String caseAcctrsncde; 		// 主账户入组原因
	private Integer caseAcctDlqdays; 	// 主账户延滞天数
	private Date caseAcctdtopen;		// 主账户开户日期
	private Date caseStartDate;			// 主帐户进入催收系统日期
	private Date lastRcDate; 			// 主账户上次回退日期
	private Integer caseAcctStmtCyc; 	// 主账户账单日
	private String casePrdCode;			// 主账户产品类别代码

	private String custEntityId; 		// 客户索引号
	private String custnbr; 			// 客户号
	private BigDecimal caseCustcrlmtp; 	// 客户永久信用额
	private String caseCustCstcls; 		// 客户类别
	private String caseCustidtype;		// 客户证件类型
	private String caseCustidnbr;		// 客户证件号码

	private MyCaseHS myCaseHS;
	private CustomerHS customerHS;
	private Set accountsHS = new HashSet(0);
	private Set modifyHistorysHS;
	private RemindCode userRemindCode;

	private String lstActionName;		// 最近一次行动名称
	private String lstActionId;			// 最近一次行动索引号
	private Timestamp lstActionTime; 	// 最近一次行动时间

	private String prevTaskTypeId; 		// 案件昨天所属的任务队列
	private String prevTaskId; 			// 案件昨天的任务索引号
	private String prevPositionId; 		// 案件昨天所属的岗位
	private String prevUserId; 			// 案件昨天所属的催收员

	private String currTaskTypeId; 		// 案件当前所属的任务队列
	private String currTaskId; 			// 案件当前的任务索引号
	private String currPositionId; 		// 案件当前所属的岗位
	private String currUserId; 			// 案件当前所属的催收员

	private Date actToWorkDate; 		// 当前任务重排日期
	private Time actAppointTime; 		// 当前任务约会时间

	private String prevAgentId; 		// 前次委外机构ID
	private String currAgentId; 		// 当前委外机构ID

	private String lastSmsTmt; 			// 最近一次SMS发送模板
	private Timestamp lastSmsTime; 		// 最近一次SMS发送时间
	private String lastSmsUser; 		// 最近一次SMS触发模式
	private String lastLetterTmt; 		// 最近一次Letter发送模板
	private Timestamp lastLetterTime; 	// 最近一次Letter发送时间
	private String lastLetterUser; 		// 最近一次Letter触发模式
	private String lastEmailTmt; 		// 最近一次Email发送模板
	private Timestamp lastEmailTime; 	// 最近一次Email发送时间
	private String lastEmailUser; 		// 最近一次Email触发模式

	private Date actDateForUnlo; 		// 行动更新日期
	private int countNumForUnlo; 		// 无联行动统计
	private Date lastUnloDate;			// 最近一次UNLO日期

	private Date ptpBrokenDate;

	/*法催模块 */
	private String legalRebackCode; //退案代码
	private String legalRebackReason; //退案原因
	
	private String regWarnFlag;	//立案提醒标志
	private String exeWarnFlag;	//强制执行提醒标志
	private String npWarnFlag;	//撤诉提醒标志
	
	private Date lastSaleTime;	//最后零售时间
	private Date lastPaymentTime;	//最后还款时间
	private Date lastWithdrawTime;	//最后取现时间
	private String deadFlag;	//死亡案件标志
	private String missingFlag;	//失踪案件标志
	
	private String chargeOffStatus; // 核销状态
	private String chargeOffReason; // 核销原因
	private Date chargeOffDate;		// 核销日期

	/* 中信保留字段 不再维护 */

	// private Integer caseRuleRisk;
	// private String caseRuleCategory;
	// private Integer actionScore;
	// private BigDecimal lstActionTatdue;
	// private BigDecimal lstActionCurBal;
	// private String caseAcctpdt;
	// private String caseAcct24sts;
	// private Integer caseAcctpdcnt;
	// private Integer caseAcct030cnt;
	// private Integer caseAcct060cnt;
	// private Integer caseAcct090cnt;
	// private Integer caseAcct120cnt;
	// private Integer caseAcct150cnt;
	// private Integer caseAcct180cnt;
	// private Integer caseAcct210cnt;
	// private BigDecimal caseCustannsal;
	// private String caseCustsex;
	// private String caseCustidnbr;
	// private Date caseAcctdtlsmt;
	// private String caseAcctbrch;
	// private BigDecimal caseAcctchlmt;
	// private BigDecimal caseAcctcrlmt;
	// private String caseAcctdlttyp;
	// private String gotoDX;
	// private String lstActionStrategy;
	// private BigDecimal dqa_ACCT120DAY;
	// private BigDecimal dqa_ACCT90DAY;
	// private BigDecimal dqa_ACCT60DAY;
	// private BigDecimal dqa_ACCT30DAY;
	// private BigDecimal dqa_ACCTPASTD;

	/* 中信忽略字段 不再使用 */

	// private Integer caseRuleScoreO;
	// private Integer caseScoreO;
	// private String caseActionO;
	// private String caseCrdsts;
	// private String caseCrdblk;
	// private String caseCrddtusr1;
	// private Date caseCrddtopen;
	// private String caseCustvip;
	// private String caseCustopscnt;
	// private String alertFlag;
	// private Date alertFlagDate;
	// private String collMethod;
	
	public String getChargeOffStatus() {
		return chargeOffStatus;
	}

	public void setChargeOffStatus(String chargeOffStatus) {
		this.chargeOffStatus = chargeOffStatus;
	}

	public String getChargeOffReason() {
		return chargeOffReason;
	}

	public void setChargeOffReason(String chargeOffReason) {
		this.chargeOffReason = chargeOffReason;
	}

	public Date getChargeOffDate() {
		return chargeOffDate;
	}

	public void setChargeOffDate(Date chargeOffDate) {
		this.chargeOffDate = chargeOffDate;
	}

	public String getIsSatisfied() {
		return isSatisfied;
	}

	public void setIsSatisfied(String isSatisfied) {
		this.isSatisfied = isSatisfied;
	}

	public CaseSumHS() {
		super();
	}

	public CaseSumHS(MyCaseHS myCase, CustomerHS customer) {
		this.myCaseHS = myCase;
		this.customerHS = customer;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public void setMyCaseHS(MyCaseHS myCaseHS) {
		this.myCaseHS = myCaseHS;
	}

	public CustomerHS getCustomerHS() {
		return customerHS;
	}

	public void setCustomerHS(CustomerHS customerHS) {
		this.customerHS = customerHS;
	}

	public BigDecimal getTotalAmountDue() {
		return this.totalAmountDue;
	}

	public void setTotalAmountDue(BigDecimal totalAmountDue) {
		this.totalAmountDue = totalAmountDue;
	}

	public BigDecimal getCurrBalance() {
		return this.currBalance;
	}

	public void setCurrBalance(BigDecimal currBalance) {
		this.currBalance = currBalance;
	}

	public Integer getCaseRuleScore() {
		return this.caseRuleScore;
	}

	public void setCaseRuleScore(Integer caseRuleScore) {
		this.caseRuleScore = caseRuleScore;
	}

	public BigDecimal getCaseCustcrlmtp() {
		return this.caseCustcrlmtp;
	}

	public void setCaseCustcrlmtp(BigDecimal caseCustcrlmtp) {
		this.caseCustcrlmtp = caseCustcrlmtp;
	}

	public String getCaseAcctcycdue() {
		return this.caseAcctcycdue;
	}

	public void setCaseAcctcycdue(String caseAcctcycdue) {
		this.caseAcctcycdue = caseAcctcycdue;
	}

	public String getCaseAcctstat() {
		return this.caseAcctstat;
	}

	public void setCaseAcctstat(String caseAcctstat) {
		this.caseAcctstat = caseAcctstat;
	}

	public String getCaseAcctnbr() {
		return this.caseAcctnbr;
	}

	public void setCaseAcctnbr(String caseAcctnbr) {
		this.caseAcctnbr = caseAcctnbr;
	}

	public String getCaseAcctbank() {
		return this.caseAcctbank;
	}

	public void setCaseAcctbank(String caseAcctbank) {
		this.caseAcctbank = caseAcctbank;
	}

	public Date getCaseStartDate() {
		return this.caseStartDate;
	}

	public void setCaseStartDate(Date caseStartDate) {
		this.caseStartDate = caseStartDate;
	}

	public String getCaseAcctrsncde() {
		return this.caseAcctrsncde;
	}

	public void setCaseAcctrsncde(String caseAcctrsncde) {
		this.caseAcctrsncde = caseAcctrsncde;
	}

	public Date getCaseAcctdtopen() {
		return this.caseAcctdtopen;
	}

	public void setCaseAcctdtopen(Date caseAcctdtopen) {
		this.caseAcctdtopen = caseAcctdtopen;
	}

	public String getCaseAcctblk() {
		return this.caseAcctblk;
	}

	public void setCaseAcctblk(String caseAcctblk) {
		this.caseAcctblk = caseAcctblk;
	}

	public Date getUpdateDate() {
		return this.updateDate;
	}

	public void setUpdateDate(Date updateDate) {
		this.updateDate = updateDate;
	}

	public Set getAccountsHS() {
		return accountsHS;
	}

	public void setAccountsHS(Set accountsHS) {
		this.accountsHS = accountsHS;
	}

	public Set getModifyHistorysHS() {
		return modifyHistorysHS;
	}

	public void setModifyHistorysHS(Set modifyHistorysHS) {
		this.modifyHistorysHS = modifyHistorysHS;
	}

	public RemindCode getUserRemindCode() {
		return userRemindCode;
	}

	public void setUserRemindCode(RemindCode userRemindCode) {
		this.userRemindCode = userRemindCode;
	}

	public MyCaseHS getMyCaseHS() {
		return myCaseHS;
	}

	public String getUpdateFlag() {
		return updateFlag;
	}

	public void setUpdateFlag(String updateFlag) {
		this.updateFlag = updateFlag;
	}

	public String getUserRemindCodeId() {
		return userRemindCodeId;
	}

	public void setUserRemindCodeId(String userRemindCodeId) {
		this.userRemindCodeId = userRemindCodeId;
	}

	public String getLstActionName() {
		return lstActionName;
	}

	public void setLstActionName(String lstActionName) {
		this.lstActionName = lstActionName;
	}

	public String getLstActionId() {
		return lstActionId;
	}

	public void setLstActionId(String lstActionId) {
		this.lstActionId = lstActionId;
	}

	public String getPlatCardFlag() {
		return platCardFlag;
	}

	public void setPlatCardFlag(String platCardFlag) {
		this.platCardFlag = platCardFlag;
	}

	public String getForeCurrFlag() {
		return foreCurrFlag;
	}

	public void setForeCurrFlag(String foreCurrFlag) {
		this.foreCurrFlag = foreCurrFlag;
	}

	public String getSmallAmtFlag() {
		return smallAmtFlag;
	}

	public void setSmallAmtFlag(String smallAmtFlag) {
		this.smallAmtFlag = smallAmtFlag;
	}

	public String getAcctEntityId() {
		return acctEntityId;
	}

	public void setAcctEntityId(String acctEntityId) {
		this.acctEntityId = acctEntityId;
	}

	public String getCustEntityId() {
		return custEntityId;
	}

	public void setCustEntityId(String custEntityId) {
		this.custEntityId = custEntityId;
	}

	public String getCustnbr() {
		return custnbr;
	}

	public void setCustnbr(String custnbr) {
		this.custnbr = custnbr;
	}

	public String getCurrTaskTypeId() {
		return currTaskTypeId;
	}

	public void setCurrTaskTypeId(String currTaskTypeId) {
		this.currTaskTypeId = currTaskTypeId;
	}

	public String getCurrTaskId() {
		return currTaskId;
	}

	public void setCurrTaskId(String currTaskId) {
		this.currTaskId = currTaskId;
	}

	public String getCurrPositionId() {
		return currPositionId;
	}

	public void setCurrPositionId(String currPositionId) {
		this.currPositionId = currPositionId;
	}

	public String getCurrUserId() {
		return currUserId;
	}

	public void setCurrUserId(String currUserId) {
		this.currUserId = currUserId;
	}

	public Date getTriadLoadDate() {
		return triadLoadDate;
	}

	public void setTriadLoadDate(Date triadLoadDate) {
		this.triadLoadDate = triadLoadDate;
	}

	public Integer getTriadScenId() {
		return triadScenId;
	}

	public void setTriadScenId(Integer triadScenId) {
		this.triadScenId = triadScenId;
	}

	public String getTriadTaskType() {
		return triadTaskType;
	}

	public void setTriadTaskType(String triadTaskType) {
		this.triadTaskType = triadTaskType;
	}

	public String getIsTrdTtChanged() {
		return isTrdTtChanged;
	}

	public void setIsTrdTtChanged(String isTrdTtChanged) {
		this.isTrdTtChanged = isTrdTtChanged;
	}

	public Timestamp getLstActionTime() {
		return lstActionTime;
	}

	public void setLstActionTime(Timestamp lstActionTime) {
		this.lstActionTime = lstActionTime;
	}

	public Date getActToWorkDate() {
		return actToWorkDate;
	}

	public void setActToWorkDate(Date actToWorkDate) {
		this.actToWorkDate = actToWorkDate;
	}

	public Time getActAppointTime() {
		return actAppointTime;
	}

	public void setActAppointTime(Time actAppointTime) {
		this.actAppointTime = actAppointTime;
	}

	public String getPrevAgentId() {
		return prevAgentId;
	}

	public void setPrevAgentId(String prevAgentId) {
		this.prevAgentId = prevAgentId;
	}

	public String getCurrAgentId() {
		return currAgentId;
	}

	public void setCurrAgentId(String currAgentId) {
		this.currAgentId = currAgentId;
	}

	public String getLastSmsTmt() {
		return lastSmsTmt;
	}

	public void setLastSmsTmt(String lastSmsTmt) {
		this.lastSmsTmt = lastSmsTmt;
	}

	public Timestamp getLastSmsTime() {
		return lastSmsTime;
	}

	public void setLastSmsTime(Timestamp lastSmsTime) {
		this.lastSmsTime = lastSmsTime;
	}

	public String getLastSmsUser() {
		return lastSmsUser;
	}

	public void setLastSmsUser(String lastSmsUser) {
		this.lastSmsUser = lastSmsUser;
	}

	public String getLastLetterTmt() {
		return lastLetterTmt;
	}

	public void setLastLetterTmt(String lastLetterTmt) {
		this.lastLetterTmt = lastLetterTmt;
	}

	public Timestamp getLastLetterTime() {
		return lastLetterTime;
	}

	public void setLastLetterTime(Timestamp lastLetterTime) {
		this.lastLetterTime = lastLetterTime;
	}

	public String getLastLetterUser() {
		return lastLetterUser;
	}

	public void setLastLetterUser(String lastLetterUser) {
		this.lastLetterUser = lastLetterUser;
	}

	public String getLastEmailTmt() {
		return lastEmailTmt;
	}

	public void setLastEmailTmt(String lastEmailTmt) {
		this.lastEmailTmt = lastEmailTmt;
	}

	public Timestamp getLastEmailTime() {
		return lastEmailTime;
	}

	public void setLastEmailTime(Timestamp lastEmailTime) {
		this.lastEmailTime = lastEmailTime;
	}

	public String getLastEmailUser() {
		return lastEmailUser;
	}

	public void setLastEmailUser(String lastEmailUser) {
		this.lastEmailUser = lastEmailUser;
	}

	public Date getActDateForUnlo() {
		return actDateForUnlo;
	}

	public void setActDateForUnlo(Date actDateForUnlo) {
		this.actDateForUnlo = actDateForUnlo;
	}

	public int getCountNumForUnlo() {
		return countNumForUnlo;
	}

	public void setCountNumForUnlo(int countNumForUnlo) {
		this.countNumForUnlo = countNumForUnlo;
	}

	public String getTriadAcctId() {
		return triadAcctId;
	}

	public void setTriadAcctId(String triadAcctId) {
		this.triadAcctId = triadAcctId;
	}

	public String getCollcAcctId() {
		return collcAcctId;
	}

	public void setCollcAcctId(String collcAcctId) {
		this.collcAcctId = collcAcctId;
	}

	public String getPrimAcctRsn() {
		return primAcctRsn;
	}

	public void setPrimAcctRsn(String primAcctRsn) {
		this.primAcctRsn = primAcctRsn;
	}

	public String getPtpBroken() {
		return ptpBroken;
	}

	public void setPtpBroken(String ptpBroken) {
		this.ptpBroken = ptpBroken;
	}

	public Date getLastRcDate() {
		return lastRcDate;
	}

	public void setLastRcDate(Date lastRcDate) {
		this.lastRcDate = lastRcDate;
	}

	public String getTodayRcFlag() {
		return todayRcFlag;
	}

	public void setTodayRcFlag(String todayRcFlag) {
		this.todayRcFlag = todayRcFlag;
	}

	public String getCaseCustCstcls() {
		return caseCustCstcls;
	}

	public void setCaseCustCstcls(String caseCustCstcls) {
		this.caseCustCstcls = caseCustCstcls;
	}

	public Integer getCaseAcctDlqdays() {
		return caseAcctDlqdays;
	}

	public void setCaseAcctDlqdays(Integer caseAcctDlqdays) {
		this.caseAcctDlqdays = caseAcctDlqdays;
	}

	public Integer getCaseAcctStmtCyc() {
		return caseAcctStmtCyc;
	}

	public void setCaseAcctStmtCyc(Integer caseAcctStmtCyc) {
		this.caseAcctStmtCyc = caseAcctStmtCyc;
	}

	public String getCasePrdCode() {
		return casePrdCode;
	}

	public void setCasePrdCode(String casePrdCode) {
		this.casePrdCode = casePrdCode;
	}

	public String getCorpCaseFlag() {
		return corpCaseFlag;
	}

	public void setCorpCaseFlag(String corpCaseFlag) {
		this.corpCaseFlag = corpCaseFlag;
	}

	public String getJustFeeFlag() {
		return justFeeFlag;
	}

	public void setJustFeeFlag(String justFeeFlag) {
		this.justFeeFlag = justFeeFlag;
	}

	public Date getLastUnloDate() {
		return lastUnloDate;
	}

	public void setLastUnloDate(Date lastUnloDate) {
		this.lastUnloDate = lastUnloDate;
	}

	public String getCaseCustidtype() {
		return caseCustidtype;
	}

	public void setCaseCustidtype(String caseCustidtype) {
		this.caseCustidtype = caseCustidtype;
	}

	public String getCaseCustidnbr() {
		return caseCustidnbr;
	}

	public void setCaseCustidnbr(String caseCustidnbr) {
		this.caseCustidnbr = caseCustidnbr;
	}

	public String getPrevTaskTypeId() {
		return prevTaskTypeId;
	}

	public void setPrevTaskTypeId(String prevTaskTypeId) {
		this.prevTaskTypeId = prevTaskTypeId;
	}

	public String getPrevTaskId() {
		return prevTaskId;
	}

	public void setPrevTaskId(String prevTaskId) {
		this.prevTaskId = prevTaskId;
	}

	public String getPrevPositionId() {
		return prevPositionId;
	}

	public void setPrevPositionId(String prevPositionId) {
		this.prevPositionId = prevPositionId;
	}

	public String getPrevUserId() {
		return prevUserId;
	}

	public void setPrevUserId(String prevUserId) {
		this.prevUserId = prevUserId;
	}

	public Date getPtpBrokenDate() {
		return ptpBrokenDate;
	}

	public void setPtpBrokenDate(Date ptpBrokenDate) {
		this.ptpBrokenDate = ptpBrokenDate;
	}

	public String getLegalRebackCode() {
		return legalRebackCode;
	}

	public void setLegalRebackCode(String legalRebackCode) {
		this.legalRebackCode = legalRebackCode;
	}

	public String getLegalRebackReason() {
		return legalRebackReason;
	}

	public void setLegalRebackReason(String legalRebackReason) {
		this.legalRebackReason = legalRebackReason;
	}

	public String getRegWarnFlag() {
		return regWarnFlag;
	}

	public void setRegWarnFlag(String regWarnFlag) {
		this.regWarnFlag = regWarnFlag;
	}

	public String getExeWarnFlag() {
		return exeWarnFlag;
	}

	public void setExeWarnFlag(String exeWarnFlag) {
		this.exeWarnFlag = exeWarnFlag;
	}

	public String getNpWarnFlag() {
		return npWarnFlag;
	}

	public void setNpWarnFlag(String npWarnFlag) {
		this.npWarnFlag = npWarnFlag;
	}

	public Date getLastSaleTime() {
		return lastSaleTime;
	}

	public void setLastSaleTime(Date lastSaleTime) {
		this.lastSaleTime = lastSaleTime;
	}

	public Date getLastPaymentTime() {
		return lastPaymentTime;
	}

	public void setLastPaymentTime(Date lastPaymentTime) {
		this.lastPaymentTime = lastPaymentTime;
	}

	public Date getLastWithdrawTime() {
		return lastWithdrawTime;
	}

	public void setLastWithdrawTime(Date lastWithdrawTime) {
		this.lastWithdrawTime = lastWithdrawTime;
	}

	public String getDeadFlag() {
		return deadFlag;
	}

	public void setDeadFlag(String deadFlag) {
		this.deadFlag = deadFlag;
	}

	public String getMissingFlag() {
		return missingFlag;
	}

	public void setMissingFlag(String missingFlag) {
		this.missingFlag = missingFlag;
	}

	// public String getCustEntityId() {
	// return custEntityId;
	// }
	//
	//
	// public void setCustEntityId(String custEntityId) {
	// this.custEntityId = custEntityId;
	// }

}
