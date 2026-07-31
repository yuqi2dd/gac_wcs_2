package com.worldline.wcs.web.casemanager.collectiontasks.dto;

/**
 * 任务详情人工发送短信请求。
 * receiverMode: 0=下拉收件人，1=自定义号码（对齐旧 msgReceiver）。
 */
public class CollectionSmsRequest {

    private String templateId;
    /** 0=下拉手机号 / 1=自定义号码 */
    private String receiverMode;
    private String receiverKey;
    private String customPhone;
    private String smsContent;

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getReceiverMode() {
        return receiverMode;
    }

    public void setReceiverMode(String receiverMode) {
        this.receiverMode = receiverMode;
    }

    public String getReceiverKey() {
        return receiverKey;
    }

    public void setReceiverKey(String receiverKey) {
        this.receiverKey = receiverKey;
    }

    public String getCustomPhone() {
        return customPhone;
    }

    public void setCustomPhone(String customPhone) {
        this.customPhone = customPhone;
    }

    public String getSmsContent() {
        return smsContent;
    }

    public void setSmsContent(String smsContent) {
        this.smsContent = smsContent;
    }
}
