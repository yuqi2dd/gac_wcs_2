package com.worldline.wcs.web.messagenotice.messagemanage.dto;

import java.util.List;

/**
 * 消息分页查询响应。
 */
public record MessageQueryResponse(
        List<MessageListItem> items,
        long total,
        int page,
        int size) {
}
