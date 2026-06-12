package net.atos.wcs.entity.sms;

import java.util.Date;

/**
 * DbChannelRecord entity. @author MyEclipse Persistence Tools
 */

public class DBChannelRecord implements java.io.Serializable {

	// Fields

	private String recordId;
	private String actionId;
	private String caseId;
	private Date sendTime;
	private String bpRoleCde;
	private String bpRoleDsc;
	private String bpFullname;
	private Long bpId;
	private String templateId;
	private String templateName;
	private String sendFlag;
	private String letterAddr;
	private String emailAddr;
	private String smsPhone;
	private String userId;
	private String positionId;
	private String sendType;
	private String smsResult;

	// Constructors

	/** default constructor */
	public DBChannelRecord() {
	}

	/** minimal constructor */
	public DBChannelRecord(String recordId, String actionId, String caseId,
			Date sendTime, String templateId, String userId, String sendType) {
		this.recordId = recordId;
		this.actionId = actionId;
		this.caseId = caseId;
		this.sendTime = sendTime;
		this.templateId = templateId;
		this.userId = userId;
		this.sendType = sendType;
	}

	/** full constructor */
	public DBChannelRecord(String recordId, String actionId, String caseId,
			Date sendTime, String bpRoleCde, String bpRoleDsc,
			String bpFullname, Long bpId, String templateId,
			String templateName, String sendFlag, String letterAddr,
			String emailAddr, String smsPhone, String userId,
			String positionId, String sendType, String smsResult) {
		this.recordId = recordId;
		this.actionId = actionId;
		this.caseId = caseId;
		this.sendTime = sendTime;
		this.bpRoleCde = bpRoleCde;
		this.bpRoleDsc = bpRoleDsc;
		this.bpFullname = bpFullname;
		this.bpId = bpId;
		this.templateId = templateId;
		this.templateName = templateName;
		this.sendFlag = sendFlag;
		this.letterAddr = letterAddr;
		this.emailAddr = emailAddr;
		this.smsPhone = smsPhone;
		this.userId = userId;
		this.positionId = positionId;
		this.sendType = sendType;
		this.smsResult = smsResult;
	}

	// Property accessors

	public String getRecordId() {
		return this.recordId;
	}

	public void setRecordId(String recordId) {
		this.recordId = recordId;
	}

	public String getActionId() {
		return this.actionId;
	}

	public void setActionId(String actionId) {
		this.actionId = actionId;
	}

	public String getCaseId() {
		return this.caseId;
	}

	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}

	public Date getSendTime() {
		return this.sendTime;
	}

	public void setSendTime(Date sendTime) {
		this.sendTime = sendTime;
	}

	public String getBpRoleCde() {
		return this.bpRoleCde;
	}

	public void setBpRoleCde(String bpRoleCde) {
		this.bpRoleCde = bpRoleCde;
	}

	public String getBpRoleDsc() {
		return this.bpRoleDsc;
	}

	public void setBpRoleDsc(String bpRoleDsc) {
		this.bpRoleDsc = bpRoleDsc;
	}

	public String getBpFullname() {
		return this.bpFullname;
	}

	public void setBpFullname(String bpFullname) {
		this.bpFullname = bpFullname;
	}

	public Long getBpId() {
		return this.bpId;
	}

	public void setBpId(Long bpId) {
		this.bpId = bpId;
	}

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public String getTemplateName() {
		return this.templateName;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}

	public String getSendFlag() {
		return this.sendFlag;
	}

	public void setSendFlag(String sendFlag) {
		this.sendFlag = sendFlag;
	}

	public String getLetterAddr() {
		return this.letterAddr;
	}

	public void setLetterAddr(String letterAddr) {
		this.letterAddr = letterAddr;
	}

	public String getEmailAddr() {
		return this.emailAddr;
	}

	public void setEmailAddr(String emailAddr) {
		this.emailAddr = emailAddr;
	}

	public String getSmsPhone() {
		return this.smsPhone;
	}

	public void setSmsPhone(String smsPhone) {
		this.smsPhone = smsPhone;
	}

	public String getUserId() {
		return this.userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getPositionId() {
		return this.positionId;
	}

	public void setPositionId(String positionId) {
		this.positionId = positionId;
	}

	public String getSendType() {
		return this.sendType;
	}

	public void setSendType(String sendType) {
		this.sendType = sendType;
	}

	public String getSmsResult() {
		return this.smsResult;
	}

	public void setSmsResult(String smsResult) {
		this.smsResult = smsResult;
	}

}