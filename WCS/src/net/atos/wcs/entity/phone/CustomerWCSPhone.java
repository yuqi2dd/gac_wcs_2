package net.atos.wcs.entity.phone;

import java.util.Date;
import java.util.UUID;


/**
 * BdCaseMemo entity. @author MyEclipse Persistence Tools
 */

public class CustomerWCSPhone implements java.io.Serializable {

	// Fields
	//ID
	private String id;
	//合同ID
	private String contractId;
	//客户ID
	private String bpId;
	//客户姓名、
	private String bpName;
	//客户角色
	private String bpRole;
	//客户角色编号
	private String bpRoleCde;
	//电话类型
	private String phoneType;
	//电话类型编号
	private String phoneTypeCde;
	//电话号码
	private String phoneNo;
	//国家编号
	private String countryCode;
	//区号
	private String areaCode;
	//其他号码
	private String otherPhoneNbr;
	//电话序号
	private String phoneSeq;
	//数据来源如来自CMS或者WCS
	private String msgSource;
	//电话号码是否有效
	private String validateInfo;
	//同步状态
	private String status;
	//备注
	private String comment;
	
	public String getContractId() {
		return contractId;
	}
	public void setContractId(String contractId) {
		this.contractId = contractId;
	}
	public String getBpId() {
		return bpId;
	}
	public void setBpId(String bpId) {
		this.bpId = bpId;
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
	public String getPhoneType() {
		return phoneType;
	}
	public void setPhoneType(String phoneType) {
		this.phoneType = phoneType;
	}
	public String getPhoneNo() {
		return phoneNo;
	}
	public void setPhoneNo(String phoneNo) {
		this.phoneNo = phoneNo;
	}
	public String getMsgSource() {
		return msgSource;
	}
	public void setMsgSource(String msgSource) {
		this.msgSource = msgSource;
	}
	public String getValidateInfo() {
		return validateInfo;
	}
	public void setValidateInfo(String validateInfo) {
		this.validateInfo = validateInfo;
	}
	public String getPhoneTypeCde() {
		return phoneTypeCde;
	}
	public void setPhoneTypeCde(String phoneTypeCde) {
		this.phoneTypeCde = phoneTypeCde;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getAreaCode() {
		return areaCode;
	}
	public void setAreaCode(String areaCode) {
		this.areaCode = areaCode;
	}
	public String getPhoneSeq() {
		return phoneSeq;
	}
	public void setPhoneSeq(String phoneSeq) {
		this.phoneSeq = phoneSeq;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getOtherPhoneNbr() {
		return otherPhoneNbr;
	}
	public void setOtherPhoneNbr(String otherPhoneNbr) {
		this.otherPhoneNbr = otherPhoneNbr;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public String getComment() {
		return comment;
	}
	public void setComment(String comment) {
		this.comment = comment;
	}


	

}