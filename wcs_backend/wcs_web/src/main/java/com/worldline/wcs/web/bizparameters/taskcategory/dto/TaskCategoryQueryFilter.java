package com.worldline.wcs.web.bizparameters.taskcategory.dto;

/**
 * 任务类型分页查询条件。
 */
public record TaskCategoryQueryFilter(
        String taskCategoryId,
        String caseTypeId,
        String taskCategoryNameCn,
        String taskCategoryNameEn,
        String hangupFlag,
        String isSysCategory,
        String queryField,
        String queryValue) {
}
