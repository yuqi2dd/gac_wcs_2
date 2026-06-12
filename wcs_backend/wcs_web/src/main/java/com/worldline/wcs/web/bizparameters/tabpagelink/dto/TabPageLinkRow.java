package com.worldline.wcs.web.bizparameters.tabpagelink.dto;

public record TabPageLinkRow(
        String id,
        String type,
        String typeNameCn,
        String typeNameEn,
        String caseTypeId,
        String caseTypeNameCn,
        String caseTypeNameEn,
        String taskCategoryId,
        String taskCategoryNameCn,
        String taskCategoryNameEn,
        String tabPageCode,
        String tabPageName,
        String tabPageNameEn,
        String positionId,
        String positionName,
        String positionNameEn,
        String isSme,
        String isSmeNameCn,
        String isSmeNameEn,
        Integer pageOrder) {
}
