package net.atos.wcs.webservice.callDDAccountWebService;

public class DDAccountInfo {
	private String note;//调用接口描述信息
	private String requestNo;//合同请求编号，其值统计合同编号请求次数
	private String contractNo;//其值为合同编号即外部合同号
	private String requestUserID;//请求用户ID
	private String requestUser;//请求用户姓名
	private String requestDate;//调用接口日期
	private String requestTime;//调用接口时间
	private String comment;//请求备注
	//返回结果字段
	private String result;//返回结果状态,1标识调用成功，2表示调用失败
	private String message;//返回结果信息，包含失败原因等
	private String bankName;//银行名称
	private String branchName;//支行名称
	private String bankCode;//银行编号
	private String bsbCode;
	private String accountNo;
	private String accountName;
	private String accountNameNative;
	private String agreementNo;
	public DDAccountInfo() {
		
	}
	
	public DDAccountInfo(String note, String requestNo, String contractNo,
			String requestUserID, String requestUser, String requestDate,
			String requestTime, String comment) {
		super();
		this.note = note;
		this.requestNo = requestNo;
		this.contractNo = contractNo;
		this.requestUserID = requestUserID;
		this.requestUser = requestUser;
		this.requestDate = requestDate;
		this.requestTime = requestTime;
		this.comment = comment;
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
	public String getBankName() {
		return bankName;
	}
	public void setBankName(String bankName) {
		this.bankName = bankName;
	}
	public String getBranchName() {
		return branchName;
	}
	public void setBranchName(String branchName) {
		this.branchName = branchName;
	}
	public String getBankCode() {
		return bankCode;
	}
	public void setBankCode(String bankCode) {
		this.bankCode = bankCode;
	}
	public String getBsbCode() {
		return bsbCode;
	}
	public void setBsbCode(String bsbCode) {
		this.bsbCode = bsbCode;
	}
	public String getAccountNo() {
		return accountNo;
	}
	public void setAccountNo(String accountNo) {
		this.accountNo = accountNo;
	}
	public String getAccountName() {
		return accountName;
	}
	public void setAccountName(String accountName) {
		this.accountName = accountName;
	}
	public String getAccountNameNative() {
		return accountNameNative;
	}
	public void setAccountNameNative(String accountNameNative) {
		this.accountNameNative = accountNameNative;
	}
	public String getAgreementNo() {
		return agreementNo;
	}
	public void setAgreementNo(String agreementNo) {
		this.agreementNo = agreementNo;
	}
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	
}
