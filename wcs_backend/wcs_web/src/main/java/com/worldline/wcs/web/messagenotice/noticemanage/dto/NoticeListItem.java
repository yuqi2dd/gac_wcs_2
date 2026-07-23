package com.worldline.wcs.web.messagenotice.noticemanage.dto;

/**
 * 公告列表行。
 */
public record NoticeListItem(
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
