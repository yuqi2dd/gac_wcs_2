package com.worldline.wcs.web.casemanager.collectiontasks.dto;

public record CollectionTaskNavigationContextDto(
        String taskCategoryId,
        String type,
        String currentTaskId) {
}
