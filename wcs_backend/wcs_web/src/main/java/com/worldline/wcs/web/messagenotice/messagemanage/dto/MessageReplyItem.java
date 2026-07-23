package com.worldline.wcs.web.messagenotice.messagemanage.dto;

/**
 * 消息回复行。
 */
public record MessageReplyItem(
        Integer replyId,
        String replierId,
        String replyBody,
        String replyTime) {
}
