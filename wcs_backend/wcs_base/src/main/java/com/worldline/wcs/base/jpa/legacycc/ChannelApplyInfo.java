package com.worldline.wcs.base.jpa.legacycc;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "CM_ACTION_APPLY")
public class ChannelApplyInfo {

    @Id
    @Column(name = "ACTION_APPLY_ID")
    private Long applyId;

    @Column(name = "APPLY_USERID", nullable = false)
    private String applyUserId;

    @Column(name = "APPLY_POSITION_ID", nullable = false)
    private String applyPositionId;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "APPLY_DATE")
    private Date applyDate;

    @Column(name = "TEMPLATE_ID", nullable = true, length = 8)
    private String templateId;

    @Column(name = "APPLY_CONTENT", nullable = true, length = 600)
    private String applyContent;

    @Column(name = "SEND_ADDR", nullable = true, length = 512)
    private String sendAddr;

    @Column(name = "SEND_GZIP", nullable = true, length = 6)
    private String sendGzip;

    @Column(name = "SEND_ADDR_TYPE")
    private Integer sendAddrType;

    @Column(name = "ACTION_TYPE_ID", nullable = false, length = 8)
    private String actionTypeId;

    @Column(name = "ACTION_ID", nullable = false, length = 20)
    private String actionId;

    @Column(name = "CASE_ID", nullable = false, length = 20)
    private String caseId;

    @Column(name = "CUSTNBR", nullable = true, length = 20)
    private String custNbr;

    @Lob
    @Column(name = "SEND_CONTENT")
    private String sendContent;

    @Column(name = "CONTENT_TITLE", nullable = true, length = 60)
    private String contentTitle;

    @Column(name = "CHANNEL_TYPE", nullable = false)
    private Integer channelType;

    @Column(name = "POST_MODE")
    private Integer postMode;

    @Column(name = "SEND_CITY", length = 20)
    private String sendCity;

    @Column(name = "REASON_CODE", nullable = true, length = 15)
    private String reasonCode;

    @Column(name = "CUST_ENTITY_ID", nullable = true, length = 20)
    private String custEntityId;

    @Column(name = "CONTRACT_NO")
    private String contractNo;

    public Long getApplyId() {
        return applyId;
    }

    public void setApplyId(Long applyId) {
        this.applyId = applyId;
    }

    public String getApplyUserId() {
        return applyUserId;
    }

    public void setApplyUserId(String applyUserId) {
        this.applyUserId = applyUserId;
    }

    public String getApplyPositionId() {
        return applyPositionId;
    }

    public void setApplyPositionId(String applyPositionId) {
        this.applyPositionId = applyPositionId;
    }

    public Date getApplyDate() {
        return applyDate;
    }

    public void setApplyDate(Date applyDate) {
        this.applyDate = applyDate;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getApplyContent() {
        return applyContent;
    }

    public void setApplyContent(String applyContent) {
        this.applyContent = applyContent;
    }

    public String getSendAddr() {
        return sendAddr;
    }

    public void setSendAddr(String sendAddr) {
        this.sendAddr = sendAddr;
    }

    public String getSendGzip() {
        return sendGzip;
    }

    public void setSendGzip(String sendGzip) {
        this.sendGzip = sendGzip;
    }

    public Integer getSendAddrType() {
        return sendAddrType;
    }

    public void setSendAddrType(Integer sendAddrType) {
        this.sendAddrType = sendAddrType;
    }

    public String getActionTypeId() {
        return actionTypeId;
    }

    public void setActionTypeId(String actionTypeId) {
        this.actionTypeId = actionTypeId;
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

    public String getCustNbr() {
        return custNbr;
    }

    public void setCustNbr(String custNbr) {
        this.custNbr = custNbr;
    }

    public String getSendContent() {
        return sendContent;
    }

    public void setSendContent(String sendContent) {
        this.sendContent = sendContent;
    }

    public String getContentTitle() {
        return contentTitle;
    }

    public void setContentTitle(String contentTitle) {
        this.contentTitle = contentTitle;
    }

    public Integer getChannelType() {
        return channelType;
    }

    public void setChannelType(Integer channelType) {
        this.channelType = channelType;
    }

    public Integer getPostMode() {
        return postMode;
    }

    public void setPostMode(Integer postMode) {
        this.postMode = postMode;
    }

    public String getSendCity() {
        return sendCity;
    }

    public void setSendCity(String sendCity) {
        this.sendCity = sendCity;
    }

    public String getReasonCode() {
        return reasonCode;
    }

    public void setReasonCode(String reasonCode) {
        this.reasonCode = reasonCode;
    }

    public String getCustEntityId() {
        return custEntityId;
    }

    public void setCustEntityId(String custEntityId) {
        this.custEntityId = custEntityId;
    }

    public String getContractNo() {
        return contractNo;
    }

    public void setContractNo(String contractNo) {
        this.contractNo = contractNo;
    }
}
