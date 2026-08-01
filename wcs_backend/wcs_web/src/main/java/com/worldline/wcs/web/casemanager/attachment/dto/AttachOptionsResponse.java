package com.worldline.wcs.web.casemanager.attachment.dto;

import java.util.List;

/**
 * 任务附件弹窗初始化数据：类型候选项与当前案件附件列表。
 */
public record AttachOptionsResponse(
        String taskId,
        String caseId,
        String contractNo,
        List<AttachTypeOptionDto> attachmentTypes,
        List<AttachmentRowDto> attachments) {
}
