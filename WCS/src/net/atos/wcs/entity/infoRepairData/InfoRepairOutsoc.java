package net.atos.wcs.entity.infoRepairData;

import java.sql.Timestamp;

public class InfoRepairOutsoc implements java.io.Serializable{
	private String id;
	private String caseId;
	private String contractNo;
	private String outsocName;
	private String isValid;
	private String remark;
	private String updateUser;
	private Timestamp  updateTime;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public String getContractNo() {
		return contractNo;
	}
	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}
	public String getIsValid() {
		return isValid;
	}
	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}
	public String getUpdateUser() {
		return updateUser;
	}
	public void setUpdateUser(String updateUser) {
		this.updateUser = updateUser;
	}
	public Timestamp getUpdateTime() {
		return updateTime;
	}
	public void setUpdateTime(Timestamp updateTime) {
		this.updateTime = updateTime;
	}
	public String getOutsocName() {
		return outsocName;
	}
	public void setOutsocName(String outsocName) {
		this.outsocName = outsocName;
	}
	
}
