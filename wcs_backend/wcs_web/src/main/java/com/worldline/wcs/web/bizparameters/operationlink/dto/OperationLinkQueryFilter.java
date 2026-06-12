package com.worldline.wcs.web.bizparameters.operationlink.dto;

public record OperationLinkQueryFilter(
        String type,
        String isSme,
        String caseTypeId,
        String taskCategoryId,
        String operateCode,
        String position) {
}
