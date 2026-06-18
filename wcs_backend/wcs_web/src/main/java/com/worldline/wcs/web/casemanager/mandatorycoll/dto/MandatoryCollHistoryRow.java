package com.worldline.wcs.web.casemanager.mandatorycoll.dto;

public record MandatoryCollHistoryRow(
        String contractNo,
        String operationType,
        String operationTypeLabel,
        String tagCode,
        String tagLabel,
        String operator,
        String operateTime) {
}
