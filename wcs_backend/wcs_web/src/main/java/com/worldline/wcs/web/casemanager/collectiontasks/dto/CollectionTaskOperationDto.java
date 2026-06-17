package com.worldline.wcs.web.casemanager.collectiontasks.dto;

public record CollectionTaskOperationDto(
        String operateCode,
        String operateName,
        String operateNameEn,
        Integer buttonOrder) {
}
