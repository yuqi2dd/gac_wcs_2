package net.atos.wcs.entity.proc;

import java.util.Date;

/**
 * WfTrace entity. @author MyEclipse Persistence Tools
 */

public class WfTrace implements java.io.Serializable {

	// Fields

	private String traceId;
	private String procInstId;
	private String nodeDefKey;
	private String nodeDefName;
	private String handleUser;
	private Date handleTime;
	private String handleResult;
	private String caseId;
	private String comments;
	private String memo;//±¸×¢

	// Constructors

	/** default constructor */
	public WfTrace() {
	}

	// Property accessors

	public String getTraceId() {
		return this.traceId;
	}

	public void setTraceId(String traceId) {
		this.traceId = traceId;
	}

	public String getProcInstId() {
		return this.procInstId;
	}

	public void setProcInstId(String procInstId) {
		this.procInstId = procInstId;
	}

	public String getNodeDefKey() {
		return nodeDefKey;
	}

	public void setNodeDefKey(String nodeDefKey) {
		this.nodeDefKey = nodeDefKey;
	}

	public String getNodeDefName() {
		return nodeDefName;
	}

	public void setNodeDefName(String nodeDefName) {
		this.nodeDefName = nodeDefName;
	}

	public String getHandleUser() {
		return this.handleUser;
	}

	public void setHandleUser(String handleUser) {
		this.handleUser = handleUser;
	}

	public Date getHandleTime() {
		return this.handleTime;
	}

	public void setHandleTime(Date handleTime) {
		this.handleTime = handleTime;
	}

	public String getHandleResult() {
		return this.handleResult;
	}

	public void setHandleResult(String handleResult) {
		this.handleResult = handleResult;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public String getComments() {
		return this.comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

}