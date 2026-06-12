package com.worldline.wcs.web.bizparameters.taskcategory.dto;

public record TaskCategoryDto(
        String taskCategoryId,
        String caseTypeId,
        String taskCategoryNameCn,
        String taskCategoryNameEn,
        String hangupFlag,
        String assignMethod,
        String assignStrategy,
        String hand,
        String isSysCategory) {
}
