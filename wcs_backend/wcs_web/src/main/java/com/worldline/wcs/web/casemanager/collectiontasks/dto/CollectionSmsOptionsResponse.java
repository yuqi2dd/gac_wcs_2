package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

/**
 * 任务详情「短信」弹窗候选项与预览正文。
 * 对齐旧 CCSMS.PreSendSMS / ChangeUser。
 */
public record CollectionSmsOptionsResponse(
        String taskId,
        String caseId,
        String contractNo,
        boolean noTemplate,
        boolean noPhoneNbr,
        List<CollectionSmsOptionDto> templates,
        String selectedTemplateId,
        List<CollectionSmsReceiverDto> receivers,
        String selectedReceiverKey,
        String smsContent) {}
