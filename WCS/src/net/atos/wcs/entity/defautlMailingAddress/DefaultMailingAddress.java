package net.atos.wcs.entity.defautlMailingAddress;

public class DefaultMailingAddress {
	//合同ID
	private String contractId;
	//客户姓名、
	private String bpName;
	//客户角色
	private String bpRole;
	//客户角色编号
	private String bpRoleCde;
	//是否为默认手机号
	private String isMailingDefault;
	//默认邮寄地址
	private String defaultAddressDetail;
	//默认地址类型编号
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
	public String getIsMailingDefault() {
		return isMailingDefault;
	}
	public void setIsMailingDefault(String isMailingDefault) {
		this.isMailingDefault = isMailingDefault;
	}
	public String getDefaultAddressDetail() {
		return defaultAddressDetail;
	}
	public void setDefaultAddressDetail(String defaultAddressDetail) {
		this.defaultAddressDetail = defaultAddressDetail;
	}

}
