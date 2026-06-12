package net.atos.wcs.entity.defautlSMS;

public class DefaultSMS {
	//合同ID
	private String contractId;
	//客户姓名、
	private String bpName;
	//客户角色
	private String bpRole;
	//客户角色编号
	private String bpRoleCde;
	//是否为默认手机号
	private String isDefault;
	//默认号码
	private String defaultPhoneNo;
	//默认电话类型编号
	private String defaultTypeCde;
	//数据来源如来自CMS或者WCS
	private String msgSource;
	//是否有效
	public String getContractId() {
		return contractId;
	}
	public void setContractId(String contractId) {
		this.contractId = contractId;
	}
	public String getBpName() {
		return bpName;
	}
	public void setBpName(String bpName) {
		this.bpName = bpName;
	}
	public String getBpRole() {
		return bpRole;
	}
	public void setBpRole(String bpRole) {
		this.bpRole = bpRole;
	}
	public String getBpRoleCde() {
		return bpRoleCde;
	}
	public void setBpRoleCde(String bpRoleCde) {
		this.bpRoleCde = bpRoleCde;
	}
	public String getIsDefault() {
		return isDefault;
	}
	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

	public String getMsgSource() {
		return msgSource;
	}
	public void setMsgSource(String msgSource) {
		this.msgSource = msgSource;
	}
	public String getDefaultTypeCde() {
		return defaultTypeCde;
	}
	public void setDefaultTypeCde(String defaultTypeCde) {
		this.defaultTypeCde = defaultTypeCde;
	}
	public String getDefaultPhoneNo() {
		return defaultPhoneNo;
	}
	public void setDefaultPhoneNo(String defaultPhoneNo) {
		this.defaultPhoneNo = defaultPhoneNo;
	}
	
}
