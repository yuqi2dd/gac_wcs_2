package com.worldline.wcs.web.rulemanager.dataselector.dto;

/** 保存请求中的单列条件输入。 */
public record ConditionColumnInput(String name, String operator, String value) {}
