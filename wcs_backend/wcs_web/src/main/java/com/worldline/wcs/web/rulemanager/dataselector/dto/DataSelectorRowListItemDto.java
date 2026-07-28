package com.worldline.wcs.web.rulemanager.dataselector.dto;

import java.util.Map;

/**
 * 列表行：条件按 columnName 索引，便于按元数据顺序渲染。
 */
public record DataSelectorRowListItemDto(
        String rowId,
        String rowResult,
        String rowResultName,
        String obType,
        Map<String, ConditionColumnViewDto> columns) {}
