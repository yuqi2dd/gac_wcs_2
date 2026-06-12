package net.atos.wcs.entity.pboc;

public class PbocReturnInfo {
	//PBOC报告的存放文件夹地址
	private String pbocPath;
	//开户数Open_Trade_Num
	private String openTradeNum;
	//信用卡开户数
	private String openCreditCardNum;
	//房产抵押贷款数
	private String residentialMortgageNum;
	//逾期30天以上的次数
	private String overdue30dayNum;
	//逾期60天以上的次数
	private String overdue60dayNum;
	//房产抵押按揭还款逾期60天以上次数
	private String residentialMortgageOverdue60dayNum;
	//信用卡使用额度
	private String creditUsedlimit;
	//个人贷款月供额
	private String loansMonthlyPayment;
	//信用卡总额度
	private String creditTotalLimit;
	//个人贷款笔数
	private String personalLoanNum;
	//个人贷款总余额
	private String personalLoanTotalBalance;
	//Pboc报告的存放文件地址
	private String pbocReportPath;
	//查询类型：自动、复制
	private String searchType;
	//PBOC查询时间
	private String searchDate;
	//返回代码
	private String returnCode;
	//返回信息
	private String returnMessage;
	public String getPbocPath() {
		return pbocPath;
	}
	public void setPbocPath(String pbocPath) {
		this.pbocPath = pbocPath;
	}
	public String getOpenTradeNum() {
		return openTradeNum;
	}
	public void setOpenTradeNum(String openTradeNum) {
		this.openTradeNum = openTradeNum;
	}
	public String getOpenCreditCardNum() {
		return openCreditCardNum;
	}
	public void setOpenCreditCardNum(String openCreditCardNum) {
		this.openCreditCardNum = openCreditCardNum;
	}
	public String getResidentialMortgageNum() {
		return residentialMortgageNum;
	}
	public void setResidentialMortgageNum(String residentialMortgageNum) {
		this.residentialMortgageNum = residentialMortgageNum;
	}
	public String getOverdue30dayNum() {
		return overdue30dayNum;
	}
	public void setOverdue30dayNum(String overdue30dayNum) {
		this.overdue30dayNum = overdue30dayNum;
	}
	public String getOverdue60dayNum() {
		return overdue60dayNum;
	}
	public void setOverdue60dayNum(String overdue60dayNum) {
		this.overdue60dayNum = overdue60dayNum;
	}
	public String getResidentialMortgageOverdue60dayNum() {
		return residentialMortgageOverdue60dayNum;
	}
	public void setResidentialMortgageOverdue60dayNum(
			String residentialMortgageOverdue60dayNum) {
		this.residentialMortgageOverdue60dayNum = residentialMortgageOverdue60dayNum;
	}
	public String getCreditUsedlimit() {
		return creditUsedlimit;
	}
	public void setCreditUsedlimit(String creditUsedlimit) {
		this.creditUsedlimit = creditUsedlimit;
	}
	public String getLoansMonthlyPayment() {
		return loansMonthlyPayment;
	}
	public void setLoansMonthlyPayment(String loansMonthlyPayment) {
		this.loansMonthlyPayment = loansMonthlyPayment;
	}
	public String getCreditTotalLimit() {
		return creditTotalLimit;
	}
	public void setCreditTotalLimit(String creditTotalLimit) {
		this.creditTotalLimit = creditTotalLimit;
	}
	public String getPersonalLoanNum() {
		return personalLoanNum;
	}
	public void setPersonalLoanNum(String personalLoanNum) {
		this.personalLoanNum = personalLoanNum;
	}
	public String getPersonalLoanTotalBalance() {
		return personalLoanTotalBalance;
	}
	public void setPersonalLoanTotalBalance(String personalLoanTotalBalance) {
		this.personalLoanTotalBalance = personalLoanTotalBalance;
	}
	public String getPbocReportPath() {
		return pbocReportPath;
	}
	public void setPbocReportPath(String pbocReportPath) {
		this.pbocReportPath = pbocReportPath;
	}
	public String getSearchType() {
		return searchType;
	}
	public void setSearchType(String searchType) {
		this.searchType = searchType;
	}
	public String getSearchDate() {
		return searchDate;
	}
	public void setSearchDate(String searchDate) {
		this.searchDate = searchDate;
	}
	public String getReturnCode() {
		return returnCode;
	}
	public void setReturnCode(String returnCode) {
		this.returnCode = returnCode;
	}
	public String getReturnMessage() {
		return returnMessage;
	}
	public void setReturnMessage(String returnMessage) {
		this.returnMessage = returnMessage;
	}
	
	
	
}
