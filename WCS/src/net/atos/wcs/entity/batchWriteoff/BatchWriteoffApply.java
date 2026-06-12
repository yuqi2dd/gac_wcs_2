package net.atos.wcs.entity.batchWriteoff;

import java.sql.Timestamp;

public class BatchWriteoffApply {
	private String id;
	private String caseId;
	private String contractNo;
	private String remark;
	private String ncaWriteoffFlag;
	private String writeOffReason;
	private Timestamp updateTime;
	private String updateUser;
	private String applyStatus;
	private String insertBatch;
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
	public String getRemark() {
		return remark;
	}
	public void setRemark(String remark) {
		this.remark = remark;
	}
	public String getNcaWriteoffFlag() {
		return ncaWriteoffFlag;
	}
	public void setNcaWriteoffFlag(String ncaWriteoffFlag) {
		this.ncaWriteoffFlag = ncaWriteoffFlag;
	}
	public String getWriteOffReason() {
		return writeOffReason;
	}
	public void setWriteOffReason(String writeOffReason) {
		this.writeOffReason = writeOffReason;
	}
	public Timestamp getUpdateTime() {
		return updateTime;
	}
	public void setUpdateTime(Timestamp updateTime) {
		this.updateTime = updateTime;
	}
	public String getUpdateUser() {
		return updateUser;
	}
	public void setUpdateUser(String updateUser) {
		this.updateUser = updateUser;
	}
	public String getApplyStatus() {
		return applyStatus;
	}
	public void setApplyStatus(String applyStatus) {
		this.applyStatus = applyStatus;
	}
	public String getInsertBatch() {
		return insertBatch;
	}
	public void setInsertBatch(String insertBatch) {
		this.insertBatch = insertBatch;
	}
	
	
}
