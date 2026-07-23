package com.worldline.wcs.web.messagenotice.noticemanage.dto;

/**
 * 更新公告请求。
 */
public record NoticeUpdateRequest(
        Integer noticeId,
        String title,
        String body,
        String invalidDate) {
}
