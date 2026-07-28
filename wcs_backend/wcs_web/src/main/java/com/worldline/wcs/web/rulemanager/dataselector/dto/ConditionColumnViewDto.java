package com.worldline.wcs.web.rulemanager.dataselector.dto;

/** 单条条件列的展示值。 */
public record ConditionColumnViewDto(
        String columnName, String columnOperator, String columnValue, String columnType) {}
