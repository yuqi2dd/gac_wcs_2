package com.worldline.wcs.web.casemanager.attachment.dto;

/**
 * 任务附件列表行。
 */
public record AttachmentRowDto(
        String atmtId,
        String atmtType,
        String atmtTypeName,
        String realName,
        String uploadUserId,
        String uploadPosition,
        String uploadTime) {
}
