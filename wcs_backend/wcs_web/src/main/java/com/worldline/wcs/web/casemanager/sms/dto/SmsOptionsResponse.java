package com.worldline.wcs.web.casemanager.sms.dto;

import java.util.List;

/**
 * 任务详情「短信」弹窗候选项与预览正文。
 * 对齐旧 CCSMS.PreSendSMS / ChangeUser。
 */
public record SmsOptionsResponse(
        String taskId,
        String caseId,
        String contractNo,
        boolean noTemplate,
        boolean noPhoneNbr,
        List<SmsOptionDto> templates,
        String selectedTemplateId,
        List<SmsReceiverDto> receivers,
        String selectedReceiverKey,
        String smsContent) {}
