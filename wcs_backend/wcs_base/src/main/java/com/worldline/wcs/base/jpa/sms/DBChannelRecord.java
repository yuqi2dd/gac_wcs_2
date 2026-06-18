package com.worldline.wcs.base.jpa.sms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "BD_CHANNEL_RECORD")
public class DBChannelRecord {

    @Id
    @Column(name = "RECORD_ID", length = 32)
    private String recordId;

    @Column(name = "ACTION_ID", length = 20)
    private String actionId;

    @Column(name = "CASE_ID", length = 20)
    private String caseId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SEND_TIME", nullable = false)
    private Date sendTime;

    @Column(name = "BP_ROLE_CDE", length = 5)
    private String bpRoleCde;

    @Column(name = "BP_ROLE_DSC", length = 50)
    private String bpRoleDsc;

    @Column(name = "BP_FULLNAME")
    private String bpFullname;

    @Column(name = "BP_ID")
    private Long bpId;

    @Column(name = "TEMPLATE_ID", nullable = false, length = 8)
    private String templateId;

    @Column(name = "TEMPLATE_NAME", length = 60)
    private String templateName;

    @Column(name = "SEND_FLAG", length = 5)
    private String sendFlag;

    @Column(name = "LETTER_ADDR", length = 200)
    private String letterAddr;

    @Column(name = "EMAIL_ADDR", length = 60)
    private String emailAddr;

    @Column(name = "SMS_PHONE", length = 30)
    private String smsPhone;

    @Column(name = "USER_ID", nullable = false)
    private String userId;

    @Column(name = "POSITION_ID", length = 10)
    private String positionId;

    @Column(name = "SEND_TYPE", nullable = false, length = 1)
    private String sendType;

    @Column(name = "SMS_RESULT", length = 50)
    private String smsResult;

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    public String getActionId() {
        return actionId;
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public String getCaseId() {
        return caseId;
    }

    public void setCaseId(String caseId) {
        this.caseId = caseId;
    }

    public Date getSendTime() {
        return sendTime;
    }

    public void setSendTime(Date sendTime) {
        this.sendTime = sendTime;
    }

    public String getBpRoleCde() {
        return bpRoleCde;
    }

    public void setBpRoleCde(String bpRoleCde) {
        this.bpRoleCde = bpRoleCde;
    }

    public String getBpRoleDsc() {
        return bpRoleDsc;
    }

    public void setBpRoleDsc(String bpRoleDsc) {
        this.bpRoleDsc = bpRoleDsc;
    }

    public String getBpFullname() {
        return bpFullname;
    }

    public void setBpFullname(String bpFullname) {
        this.bpFullname = bpFullname;
    }

    public Long getBpId() {
        return bpId;
    }

    public void setBpId(Long bpId) {
        this.bpId = bpId;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getSendFlag() {
        return sendFlag;
    }

    public void setSendFlag(String sendFlag) {
        this.sendFlag = sendFlag;
    }

    public String getLetterAddr() {
        return letterAddr;
    }

    public void setLetterAddr(String letterAddr) {
        this.letterAddr = letterAddr;
    }

    public String getEmailAddr() {
        return emailAddr;
    }

    public void setEmailAddr(String emailAddr) {
        this.emailAddr = emailAddr;
    }

    public String getSmsPhone() {
        return smsPhone;
    }

    public void setSmsPhone(String smsPhone) {
        this.smsPhone = smsPhone;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPositionId() {
        return positionId;
    }

    public void setPositionId(String positionId) {
        this.positionId = positionId;
    }

    public String getSendType() {
        return sendType;
    }

    public void setSendType(String sendType) {
        this.sendType = sendType;
    }

    public String getSmsResult() {
        return smsResult;
    }

    public void setSmsResult(String smsResult) {
        this.smsResult = smsResult;
    }
}
