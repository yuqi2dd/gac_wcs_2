package com.worldline.wcs.web.rulemanager.dataselector.dto;

import java.util.List;
import java.util.Map;

/** 编辑回填：行基础信息 + 条件列 + 可选结果模板列表。 */
public record DataSelectorRowDetailDto(
        String tableId,
        String tableName,
        String tableType,
        String rowId,
        String rowResult,
        String rowResultName,
        String obType,
        List<ConditionDefDto> conditionDefs,
        Map<String, ConditionColumnViewDto> columns,
        List<ResultOptionDto> resultOptions) {}
