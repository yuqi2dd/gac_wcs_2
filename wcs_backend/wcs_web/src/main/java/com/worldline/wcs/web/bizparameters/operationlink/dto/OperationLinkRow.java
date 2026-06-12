package com.worldline.wcs.web.bizparameters.operationlink.dto;

public record OperationLinkRow(
        String id,
        String type,
        String typeNameCn,
        String typeNameEn,
        String isSme,
        String isSmeNameCn,
        String isSmeNameEn,
        String operateCode,
        String operateName,
        String operateNameEn,
        String caseTypeId,
        String caseTypeNameCn,
        String caseTypeNameEn,
        String taskCategoryId,
        String taskCategoryNameCn,
        String taskCategoryNameEn,
        String position,
        String positionName,
        String positionNameEn,
        Integer buttonOrder) {
}
