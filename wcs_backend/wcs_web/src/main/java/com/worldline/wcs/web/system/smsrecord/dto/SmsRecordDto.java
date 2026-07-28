package com.worldline.wcs.web.system.smsrecord.dto;

/**
 * 短信日志记录列表行。
 * sendType 为派生展示值（自动/人工），不是表字段 BD_CHANNEL_RECORD.SEND_TYPE。
 */
public record SmsRecordDto(
        String recordId,
        String contractNo,
        String sendTime,
        String bpFullname,
        String templateId,
        String templateName,
        String smsPhone,
        String sendType) {
}
