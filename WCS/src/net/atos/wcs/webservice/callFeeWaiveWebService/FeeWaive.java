package net.atos.wcs.webservice.callFeeWaiveWebService;

public class FeeWaive {
	//请求部分字段,请求字段若无值则赋值""，即空字符串
	private String requestNo;//合同请求编号，其值统计合同编号请求次数
	private String contractNo;//其值为合同编号即外部合同号
	private String note;//调用接口描述信息
	private String feeType;//减免的费用类型1.费用减免.逾期利息减免3.月供利息减免
	private String waiveType;//减免方式1.按金额减免2.按百分比减免
	private String chargeCode;//费用编号
	private String chargeSeq;//费用的序列号
	private String waiveRental;//减免的期数，如第几期的减免
	private String ODIFromdte;//逾期利息减免时的计算日期，起始日期，YYYYMMDD格式
	private String ODITodte;//逾期利息减免时的计算日期，结束日期，YYYYMMDD格式
	private String waiveAmount;//减免的金额
	private String waivePercent;//减免的百分数，值为5代表5%
	private String requestUserID;//发起减免人的ID
	private String requestUser;//发起减免人姓名
	private String requestDate;//调用接口日期
	private String requestTime;//调用接口时间
	private String comment;//请求备注
	//返回结果字段
	private String result;//返回结果状态,1标识调用成功，2表示调用失败
	private String message;//返回结果信息，包含失败原因等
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
	public String getFeeType() {
		return feeType;
	}
	public void setFeeType(String feeType) {
		this.feeType = feeType;
	}
	public String getWaiveType() {
		return waiveType;
	}
	public void setWaiveType(String waiveType) {
		this.waiveType = waiveType;
	}
	public String getChargeCode() {
		return chargeCode;
	}
	public void setChargeCode(String chargeCode) {
		this.chargeCode = chargeCode;
	}
	public String getChargeSeq() {
		return chargeSeq;
	}
	public void setChargeSeq(String chargeSeq) {
		this.chargeSeq = chargeSeq;
	}
	public String getWaiveRental() {
		return waiveRental;
	}
	public void setWaiveRental(String waiveRental) {
		this.waiveRental = waiveRental;
	}
	public String getODIFromdte() {
		return ODIFromdte;
	}
	public void setODIFromdte(String fromdte) {
		ODIFromdte = fromdte;
	}
	public String getODITodte() {
		return ODITodte;
	}
	public void setODITodte(String todte) {
		ODITodte = todte;
	}
	public String getWaiveAmount() {
		return waiveAmount;
	}
	public void setWaiveAmount(String waiveAmount) {
		this.waiveAmount = waiveAmount;
	}
	public String getWaivePercent() {
		return waivePercent;
	}
	public void setWaivePercent(String waivePercent) {
		this.waivePercent = waivePercent;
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
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	
	
	
	
}
