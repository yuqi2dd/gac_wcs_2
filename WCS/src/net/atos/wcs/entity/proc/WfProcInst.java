package net.atos.wcs.entity.proc;

import java.sql.Timestamp;
import java.util.UUID;

/**
 * WfProcInst entity. @author MyEclipse Persistence Tools
 */

public class WfProcInst implements java.io.Serializable {

	// Fields

	private String procInstId;
	private String procDefKey;
	private String currNodeDefKey;
	private String title;
	private String caseId;
	private String contractNo;
	private String currentUser;
	private String status;
	private String instResult;
	private Timestamp createDate;
	private String applyMan;
	private Timestamp lastApproveDate;
	private String currentPosition;
	private String memo;//±¸×¢

	// Constructors

	public String getCurrentPosition() {
		return currentPosition;
	}

	public void setCurrentPosition(String currentPosition) {
		this.currentPosition = currentPosition;
	}

	public WfProcInst(String procInstId, String procDefKey,
			String currNodeDefKey, String title, String caseId,
			String contractNo, String currentUser, String status,
			String instResult, Timestamp createDate, String applyMan,
			Timestamp lastApproveDate,String currentPosition) {
		super();
		this.procInstId = procInstId;
		this.procDefKey = procDefKey;
		this.currNodeDefKey = currNodeDefKey;
		this.title = title;
		this.caseId = caseId;
		this.contractNo = contractNo;
		this.currentUser = currentUser;
		this.status = status;
		this.instResult = instResult;
		this.createDate = createDate;
		this.applyMan = applyMan;
		this.lastApproveDate = lastApproveDate;
		this.currentPosition = currentPosition;
	}

	/** default constructor */
	public WfProcInst() {
		this.procInstId = UUID.randomUUID().toString().replace("-","");
	}

	// Property accessors

	

	public String getProcInstId() {
		return this.procInstId;
	}

	public void setProcInstId(String procInstId) {
		this.procInstId = procInstId;
	}

	public String getProcDefKey() {
		return this.procDefKey;
	}

	public void setProcDefKey(String procDefKey) {
		this.procDefKey = procDefKey;
	}

	public String getCurrNodeDefKey() {
		return this.currNodeDefKey;
	}

	public void setCurrNodeDefKey(String currNodeDefKey) {
		this.currNodeDefKey = currNodeDefKey;
	}

	public String getTitle() {
		return this.title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getContractNo() {
		return this.contractNo;
	}

	public void setContractNo(String contractNo) {
		this.contractNo = contractNo;
	}

	public String getCurrentUser() {
		return this.currentUser;
	}

	public void setCurrentUser(String currentUser) {
		this.currentUser = currentUser;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getInstResult() {
		return instResult;
	}

	public void setInstResult(String instResult) {
		this.instResult = instResult;
	}

	public Timestamp getCreateDate() {
		return createDate;
	}

	public void setCreateDate(Timestamp createDate) {
		this.createDate = createDate;
	}

	public String getApplyMan() {
		return applyMan;
	}

	public void setApplyMan(String applyMan) {
		this.applyMan = applyMan;
	}

	public Timestamp getLastApproveDate() {
		return lastApproveDate;
	}

	public void setLastApproveDate(Timestamp lastApproveDate) {
		this.lastApproveDate = lastApproveDate;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}


}