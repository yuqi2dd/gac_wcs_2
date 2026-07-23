package com.worldline.wcs.web.messagenotice.noticemanage.dto;

import java.util.List;

/**
 * 新建公告请求。
 */
public record NoticeSaveRequest(
        String title,
        String body,
        String invalidDate,
        String isPushMessage,
        List<String> roles) {
}
