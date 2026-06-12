package com.worldline.wcs.web.bizparameters.casetype.dto;

public record CaseTypeQueryFilter(
        String caseTypeId,
        String caseTypeNameCn,
        String caseTypeNameEn,
        String queryField,
        String queryValue) {
}
