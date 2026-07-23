package com.worldline.wcs.web.messagenotice.messagemanage.dto;

/**
 * 回复消息请求。
 */
public record MessageReplyRequest(Integer messageId, Integer receiId, String replyBody) {
}
