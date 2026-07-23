package com.worldline.wcs.web.messagenotice.messagemanage.dto;

/**
 * 消息列表行：收件/发件共用字段。
 */
public record MessageListItem(
        Integer mrId,
        Integer messageId,
        String msgRead,
        String senderId,
        String messageTitle,
        String messageBody,
        String createTime) {
}
