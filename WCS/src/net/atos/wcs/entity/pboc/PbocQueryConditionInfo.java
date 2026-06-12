package net.atos.wcs.entity.pboc;

public class PbocQueryConditionInfo {
//PBOC查询条件
	//PBOC查询总次数
	private String no;
	//PBOC查询合同编号
	private String applicationNumber;
	//PBOC某合同的查询次数
	private String querySeqNumber;
	//查询目标总人数
	private String queryTargetNumber;
	//贷款人类型Lender_Type
	private String lenderType;
	//姓名Customer_Name
	private String customerName;
	//证件类型
	private String idTypeCode;
	//证件编号
	private String idTypeNumber;
	//用户账号
	private String userAccount;
	
	public PbocQueryConditionInfo(){
		
	}
	
	
	public PbocQueryConditionInfo(String no, String applicationNumber,
			String querySeqNumber, String queryTargetNumber, String lenderType,
			String customerName, String idTypeCode, String idTypeNumber,
			String userAccount) {
		super();
		this.no = no;
		this.applicationNumber = applicationNumber;
		this.querySeqNumber = querySeqNumber;
		this.queryTargetNumber = queryTargetNumber;
		this.lenderType = lenderType;
		this.customerName = customerName;
		this.idTypeCode = idTypeCode;
		this.idTypeNumber = idTypeNumber;
		this.userAccount = userAccount;
	}
	public String getNo() {
		return no;
	}
	public void setNo(String no) {
		this.no = no;
	}
	public String getApplicationNumber() {
		return applicationNumber;
	}
	public void setApplicationNumber(String applicationNumber) {
		this.applicationNumber = applicationNumber;
	}
	public String getQuerySeqNumber() {
		return querySeqNumber;
	}
	public void setQuerySeqNumber(String querySeqNumber) {
		this.querySeqNumber = querySeqNumber;
	}
	public String getQueryTargetNumber() {
		return queryTargetNumber;
	}
	public void setQueryTargetNumber(String queryTargetNumber) {
		this.queryTargetNumber = queryTargetNumber;
	}
	public String getLenderType() {
		return lenderType;
	}
	public void setLenderType(String lenderType) {
		this.lenderType = lenderType;
	}
	public String getCustomerName() {
		return customerName;
	}
	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}
	public String getIdTypeCode() {
		return idTypeCode;
	}
	public void setIdTypeCode(String idTypeCode) {
		this.idTypeCode = idTypeCode;
	}
	public String getIdTypeNumber() {
		return idTypeNumber;
	}
	public void setIdTypeNumber(String idTypeNumber) {
		this.idTypeNumber = idTypeNumber;
	}
	public String getUserAccount() {
		return userAccount;
	}
	public void setUserAccount(String userAccount) {
		this.userAccount = userAccount;
	}
	
	
	
	
}
