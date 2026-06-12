package com.worldline.wcs.web.bizparameters.taskcategory.dto;

public record TaskCategoryDetailResponse(
        TaskCategoryDto taskCategory,
        TaskCaseTypeDto caseType) {
}
