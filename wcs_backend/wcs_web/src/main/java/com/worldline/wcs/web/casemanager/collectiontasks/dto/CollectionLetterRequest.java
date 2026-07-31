package com.worldline.wcs.web.casemanager.collectiontasks.dto;

/** 任务详情人工发送信函请求。 */
public class CollectionLetterRequest {

    private String templateId;
    private String receiverKey;

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getReceiverKey() {
        return receiverKey;
    }

    public void setReceiverKey(String receiverKey) {
        this.receiverKey = receiverKey;
    }
}
