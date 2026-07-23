package com.worldline.wcs.web.messagenotice.noticemanage.dto;

/**
 * 公告详情。
 */
public record NoticeDetailDto(
        Integer noticeId,
        String title,
        String body,
        String createUser,
        String createDatetime,
        String modifyUser,
        String modifyDatetime,
        String invalidDate,
        boolean canEdit) {
}
