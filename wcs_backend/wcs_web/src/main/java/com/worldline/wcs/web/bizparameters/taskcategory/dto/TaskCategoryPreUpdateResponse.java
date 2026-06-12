package com.worldline.wcs.web.bizparameters.taskcategory.dto;

import java.util.List;

public record TaskCategoryPreUpdateResponse(
        List<TaskCaseTypeDto> caseTypeList,
        TaskCategoryDto taskCategory) {
}
