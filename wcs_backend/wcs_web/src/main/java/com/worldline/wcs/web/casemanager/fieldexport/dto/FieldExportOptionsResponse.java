package com.worldline.wcs.web.casemanager.fieldexport.dto;

import java.util.List;

/**
 * 任务详情「实地文书导出」弹窗初始化数据。
 * 对齐旧 FieldExport.DocList：返回文书类型列表与默认项。
 */
public record FieldExportOptionsResponse(
        String taskId,
        String caseId,
        String contractNo,
        boolean noTemplate,
        List<FieldExportOptionDto> templates,
        String selectedTemplateId) {}
