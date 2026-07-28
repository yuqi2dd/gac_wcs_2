package com.worldline.wcs.web.rulemanager.dataselector.dto;

import java.util.List;

/** 条件列元数据，供前端渲染表头与表单。 */
public record ConditionDefDto(
        String name,
        String columnName,
        String label,
        String type,
        boolean required,
        String singleLength,
        List<String> operators) {}
