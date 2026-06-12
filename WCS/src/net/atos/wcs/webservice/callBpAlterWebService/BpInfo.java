package net.atos.wcs.webservice.callBpAlterWebService;

public class BpInfo {
	//请求部分字段,请求字段若无值则赋值""，即空字符串
	private String requestNo;//合同请求编号，其值统计合同编号请求次数
	private String contractNo;//其值为合同编号即外部合同号
	private String note;//调用接口描述信息
	private String bpRole;//角色
	private String bpName;//姓名
	private String operationType;//同步类型1.电话2.地址3.邮箱
	private String phoneType;//电话类型
	private String areacode;//电话区号
	private String phoneNumber;//电话号码
	private String countryCode;//国家编号
	private String address;//地址
	private String stateCode;//省份编号
	private String cityCode;//城市编号
	private String postcode;//邮政编号
	private String addressType;//地址类型
	private String addressDefault;//默认地址
	private String emailAddress;//邮箱地址
	private String requestUserID;//请求用户ID
	private String requestUser;//请求用户姓名
	private String requestDate;//调用接口日期
	private String requestTime;//调用接口时间
	private String comment;//请求备注
	//返回结果字段
	private String result;//返回结果状态,1标识调用成功，2表示调用失败
	private String message;//返回结果信息，包含失败原因等
	
	public BpInfo(){}
	public BpInfo(String requestNo, String contractNo, String note,
			String bpRole, String bpName, String operationType,
			String phoneType, String areacode, String phoneNumber,
			String countryCode, String address, String stateCode,
			String cityCode, String postcode, String addressType,
			String addressDefault, String emailAddress, String requestUserID,
			String requestUser, String requestDate, String requestTime,
			String comment) {
		super();
		this.requestNo = requestNo;
		this.contractNo = contractNo;
		this.note = note;
		this.bpRole = bpRole;
		this.bpName = bpName;
		this.operationType = operationType;
		this.phoneType = phoneType;
		this.areacode = areacode;
		this.phoneNumber = phoneNumber;
		this.countryCode = countryCode;
		this.address = address;
		this.stateCode = stateCode;
		this.cityCode = cityCode;
		this.postcode = postcode;
		this.addressType = addressType;
		this.addressDefault = addressDefault;
		this.emailAddress = emailAddress;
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
	public String getNote() {
		return note;
	}
	public void setNote(String note) {
		this.note = note;
	}
	public String getBpRole() {
		return bpRole;
	}
	public void setBpRole(String bpRole) {
		this.bpRole = bpRole;
	}
	public String getBpName() {
		return bpName;
	}
	public void setBpName(String bpName) {
		this.bpName = bpName;
	}
	public String getOperationType() {
		return operationType;
	}
	public void setOperationType(String operationType) {
		this.operationType = operationType;
	}
	public String getPhoneType() {
		return phoneType;
	}
	public void setPhoneType(String phoneType) {
		this.phoneType = phoneType;
	}
	public String getAreacode() {
		return areacode;
	}
	public void setAreacode(String areacode) {
		this.areacode = areacode;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getStateCode() {
		return stateCode;
	}
	public void setStateCode(String stateCode) {
		this.stateCode = stateCode;
	}
	public String getCityCode() {
		return cityCode;
	}
	public void setCityCode(String cityCode) {
		this.cityCode = cityCode;
	}
	public String getPostcode() {
		return postcode;
	}
	public void setPostcode(String postcode) {
		this.postcode = postcode;
	}
	public String getAddressType() {
		return addressType;
	}
	public void setAddressType(String addressType) {
		this.addressType = addressType;
	}
	public String getAddressDefault() {
		return addressDefault;
	}
	public void setAddressDefault(String addressDefault) {
		this.addressDefault = addressDefault;
	}
	public String getEmailAddress() {
		return emailAddress;
	}
	public void setEmailAddress(String emailAddress) {
		this.emailAddress = emailAddress;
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
	
}
