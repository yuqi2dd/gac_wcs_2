package com.worldline.wcs.web.casemanager.sms.dto;

/**
 * 短信收件人候选项。
 * receiverKey 对齐旧 JSP receiver 值：roleCode,roleDsc,bpId,bpName,phoneNbr
 */
public record SmsReceiverDto(
        String receiverKey,
        String roleCode,
        String roleDsc,
        String bpId,
        String bpName,
        String phoneNbr,
        String label) {}
