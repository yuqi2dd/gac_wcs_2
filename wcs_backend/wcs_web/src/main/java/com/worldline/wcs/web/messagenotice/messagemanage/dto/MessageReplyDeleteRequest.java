package com.worldline.wcs.web.messagenotice.messagemanage.dto;

/**
 * 删除回复请求，对齐旧 RemoveReply（replyId + messageId）。
 */
public record MessageReplyDeleteRequest(Integer replyId, Integer messageId, Integer receiId) {
}
