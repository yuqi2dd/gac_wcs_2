package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.math.BigDecimal;
import java.util.Date;

@Entity
@Table(name = "RP_CHANNEL_LOG")
public class ChannelLog {

    @Id
    @Column(name = "ID")
    private Long channelLogId;

    @Column(name = "ACTION_ID", nullable = false, length = 20)
    private String actionId;

    @Column(name = "CHANNEL_TYPE", nullable = false)
    private Integer channelType;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "SEND_TIME", nullable = false)
    private Date sendTime;

    @Column(name = "ACCTNBR", nullable = true, length = 19)
    private String acctnbr;

    @Column(name = "CUST_NAME", nullable = true, length = 45)
    private String custName;

    @Column(name = "IDNBR", nullable = true, length = 18)
    private String idnbr;

    @Column(name = "TOT_AMT_DUE", nullable = true)
    private BigDecimal totAmtDue;

    @Column(name = "CURENCY", nullable = true, length = 3)
    private String curency;

    @Column(name = "CRDBLK", nullable = true, length = 2)
    private String crdBlk;

    @Column(name = "ACCTBLK", nullable = true, length = 2)
    private String acctBlk;

    @Column(name = "PSTDUE", nullable = true)
    private Integer pstDue;

    @Column(name = "TEMPLATE_ID", nullable = true, length = 8)
    private String templateId;

    @Column(name = "TEMPLATE_NAME", nullable = true, length = 60)
    private String templateName;

    @Column(name = "SEND_FLAG", nullable = true, length = 5)
    private String sendFlag;

    @Column(name = "LETTER_ADDR", nullable = true, length = 512)
    private String letterAddr;

    @Column(name = "EMAIL_ADDR", nullable = true, length = 60)
    private String emailAddr;

    @Column(name = "USER_ID", nullable = true)
    private String userId;

    @Column(name = "POSITION_ID", nullable = true, length = 10)
    private String positionId;

    @Column(name = "PHASE", nullable = true, length = 2)
    private String phase;

    public Long getChannelLogId() {
        return channelLogId;
    }

    public void setChannelLogId(Long channelLogId) {
        this.channelLogId = channelLogId;
    }

    public String getActionId() {
        return actionId;
    }

    public void setActionId(String actionId) {
        this.actionId = actionId;
    }

    public Integer getChannelType() {
        return channelType;
    }

    public void setChannelType(Integer channelType) {
        this.channelType = channelType;
    }

    public Date getSendTime() {
        return sendTime;
    }

    public void setSendTime(Date sendTime) {
        this.sendTime = sendTime;
    }

    public String getAcctnbr() {
        return acctnbr;
    }

    public void setAcctnbr(String acctnbr) {
        this.acctnbr = acctnbr;
    }

    public String getCustName() {
        return custName;
    }

    public void setCustName(String custName) {
        this.custName = custName;
    }

    public String getIdnbr() {
        return idnbr;
    }

    public void setIdnbr(String idnbr) {
        this.idnbr = idnbr;
    }

    public BigDecimal getTotAmtDue() {
        return totAmtDue;
    }

    public void setTotAmtDue(BigDecimal totAmtDue) {
        this.totAmtDue = totAmtDue;
    }

    public String getCurency() {
        return curency;
    }

    public void setCurency(String curency) {
        this.curency = curency;
    }

    public String getCrdBlk() {
        return crdBlk;
    }

    public void setCrdBlk(String crdBlk) {
        this.crdBlk = crdBlk;
    }

    public String getAcctBlk() {
        return acctBlk;
    }

    public void setAcctBlk(String acctBlk) {
        this.acctBlk = acctBlk;
    }

    public Integer getPstDue() {
        return pstDue;
    }

    public void setPstDue(Integer pstDue) {
        this.pstDue = pstDue;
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

    public String getPhase() {
        return phase;
    }

    public void setPhase(String phase) {
        this.phase = phase;
    }
}
