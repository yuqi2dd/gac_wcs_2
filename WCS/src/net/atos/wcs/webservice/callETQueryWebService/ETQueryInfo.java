package net.atos.wcs.webservice.callETQueryWebService;

public class ETQueryInfo {
	private String note;//调用接口描述信息
	private String requestNo;//合同请求编号，其值统计合同编号请求次数
	private String contractNo;//其值为合同编号即外部合同号
	private String clientDate;//客户日期
	private String cushionDays;//有效天数
	private String etChargePercent;//ET百分比
	private String etChargeWaive;//ET费用类型
	private String etPenaltyWaive;//ET罚息减免
	private String insuranceClaim;//是否保险
	private String requestUserID;//请求用户ID
	private String requestUser;//请求用户姓名
	private String requestDate;//调用接口日期
	private String requestTime;//调用接口时间
	private String comment;//请求备注
	//返回结果字段
	private String result;//返回结果状态,1标识调用成功，2表示调用失败
	private String message;//返回结果信息，包含失败原因等
	private String principalOutstanding;//本金
	private String overDueRentals;//逾期期数
	private String interestReceivables;//应收利息
	private String earlyPayoutCharges;
	private String earlyPayoutAmount;
	private String outStandingOverDueInterest;
	private String accruedOD;
	private String sundryCharges;
	private String additionalCharges;
	private String etPenalty;
	private String lessunAllocatedAmount;
	private String netreceivableAmount;
	private String terminationDate;
	private String overDueInterestDate;
	private String customerName;
	
	
	public ETQueryInfo(){}
	public ETQueryInfo(String note, String requestNo, String contractNo,
			String clientDate, String cushionDays, String etChargePercent,
			String etChargeWaive, String etPenaltyWaive, String insuranceClaim,
			String requestUserID, String requestUser, String requestDate,
			String requestTime, String comment) {
		super();
		this.note = note;
		this.requestNo = requestNo;
		this.contractNo = contractNo;
		this.clientDate = clientDate;
		this.cushionDays = cushionDays;
		this.etChargePercent = etChargePercent;
		this.etChargeWaive = etChargeWaive;
		this.etPenaltyWaive = etPenaltyWaive;
		this.insuranceClaim = insuranceClaim;
		this.requestUserID = requestUserID;
		this.requestUser = requestUser;
		this.requestDate = requestDate;
		this.requestTime = requestTime;
		this.comment = comment;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public String getRequestNo() {
		return requestNo;
	}
	public void setRequestNo(String requestNo) {
		this.requestNo = requestNo;
	}
	public String getContractNo() {
		return contractNo;
	}
	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}
	public String getClientDate() {
		return clientDate;
	}
	public void setClientDate(String clientDate) {
		this.clientDate = clientDate;
	}
	public String getCushionDays() {
		return cushionDays;
	}
	public void setCushionDays(String cushionDays) {
		this.cushionDays = cushionDays;
	}
	public String getEtChargePercent() {
		return etChargePercent;
	}
	public void setEtChargePercent(String etChargePercent) {
		this.etChargePercent = etChargePercent;
	}
	public String getEtChargeWaive() {
		return etChargeWaive;
	}
	public void setEtChargeWaive(String etChargeWaive) {
		this.etChargeWaive = etChargeWaive;
	}
	public String getEtPenaltyWaive() {
		return etPenaltyWaive;
	}
	public void setEtPenaltyWaive(String etPenaltyWaive) {
		this.etPenaltyWaive = etPenaltyWaive;
	}
	public String getInsuranceClaim() {
		return insuranceClaim;
	}
	public void setInsuranceClaim(String insuranceClaim) {
		this.insuranceClaim = insuranceClaim;
	}
	public String getRequestUserID() {
		return requestUserID;
	}
	public void setRequestUserID(String requestUserID) {
		this.requestUserID = requestUserID;
	}
	public String getRequestUser() {
		return requestUser;
	}
	public void setRequestUser(String requestUser) {
		this.requestUser = requestUser;
	}
	public String getRequestDate() {
		return requestDate;
	}
	public void setRequestDate(String requestDate) {
		this.requestDate = requestDate;
	}
	public String getRequestTime() {
		return requestTime;
	}
	public void setRequestTime(String requestTime) {
		this.requestTime = requestTime;
	}
	public String getComment() {
		return comment;
	}
	public void setComment(String comment) {
		this.comment = comment;
	}
	public String getResult() {
		return result;
	}
	public void setResult(String result) {
		this.result = result;
	}
	public String getMessage() {
		return message;
	}
	public void setMessage(String message) {
		this.message = message;
	}
	public String getPrincipalOutstanding() {
		return principalOutstanding;
	}
	public void setPrincipalOutstanding(String principalOutstanding) {
		this.principalOutstanding = principalOutstanding;
	}
	public String getOverDueRentals() {
		return overDueRentals;
	}
	public void setOverDueRentals(String overDueRentals) {
		this.overDueRentals = overDueRentals;
	}
	public String getInterestReceivables() {
		return interestReceivables;
	}
	public void setInterestReceivables(String interestReceivables) {
		this.interestReceivables = interestReceivables;
	}
	public String getEarlyPayoutCharges() {
		return earlyPayoutCharges;
	}
	public void setEarlyPayoutCharges(String earlyPayoutCharges) {
		this.earlyPayoutCharges = earlyPayoutCharges;
	}
	public String getEarlyPayoutAmount() {
		return earlyPayoutAmount;
	}
	public void setEarlyPayoutAmount(String earlyPayoutAmount) {
		this.earlyPayoutAmount = earlyPayoutAmount;
	}
	public String getOutStandingOverDueInterest() {
		return outStandingOverDueInterest;
	}
	public void setOutStandingOverDueInterest(String outStandingOverDueInterest) {
		this.outStandingOverDueInterest = outStandingOverDueInterest;
	}
	public String getAccruedOD() {
		return accruedOD;
	}
	public void setAccruedOD(String accruedOD) {
		this.accruedOD = accruedOD;
	}
	public String getSundryCharges() {
		return sundryCharges;
	}
	public void setSundryCharges(String sundryCharges) {
		this.sundryCharges = sundryCharges;
	}
	public String getAdditionalCharges() {
		return additionalCharges;
	}
	public void setAdditionalCharges(String additionalCharges) {
		this.additionalCharges = additionalCharges;
	}
	public String getEtPenalty() {
		return etPenalty;
	}
	public void setEtPenalty(String etPenalty) {
		this.etPenalty = etPenalty;
	}
	public String getLessunAllocatedAmount() {
		return lessunAllocatedAmount;
	}
	public void setLessunAllocatedAmount(String lessunAllocatedAmount) {
		this.lessunAllocatedAmount = lessunAllocatedAmount;
	}
	public String getNetreceivableAmount() {
		return netreceivableAmount;
	}
	public void setNetreceivableAmount(String netreceivableAmount) {
		this.netreceivableAmount = netreceivableAmount;
	}
	public String getTerminationDate() {
		return terminationDate;
	}
	public void setTerminationDate(String terminationDate) {
		this.terminationDate = terminationDate;
	}
	public String getOverDueInterestDate() {
		return overDueInterestDate;
	}
	public void setOverDueInterestDate(String overDueInterestDate) {
		this.overDueInterestDate = overDueInterestDate;
	}
	public String getCustomerName() {
		return customerName;
	}
	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}
	
}
