package com.worldline.wcs.web.rulemanager.dataselector.dto;

import java.util.List;

/** 列表页一次性返回表信息、条件定义与全部规则行。 */
public record DataSelectorListResponse(
        String tableId,
        String tableName,
        String tableType,
        List<ConditionDefDto> conditionDefs,
        List<DataSelectorRowListItemDto> rows) {}
