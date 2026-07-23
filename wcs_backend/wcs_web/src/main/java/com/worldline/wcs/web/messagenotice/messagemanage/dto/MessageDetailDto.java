package com.worldline.wcs.web.messagenotice.messagemanage.dto;

import java.util.List;

/**
 * 消息详情（含回复列表）；查看收件时会标记已读。
 */
public record MessageDetailDto(
        Integer messageId,
        Integer mrId,
        String senderId,
        String messageTitle,
        String messageBody,
        String createTime,
        String msgRead,
        List<String> receiverIds,
        List<MessageReplyItem> replies) {
}
