package com.worldline.wcs.web.messagenotice.messagemanage.dto;

import java.util.List;

/**
 * 发送消息请求：consumerType=position|user。
 */
public record MessageSendRequest(
        String title,
        String body,
        String consumerType,
        String isPushMessage,
        List<String> positions,
        List<String> users) {
}
