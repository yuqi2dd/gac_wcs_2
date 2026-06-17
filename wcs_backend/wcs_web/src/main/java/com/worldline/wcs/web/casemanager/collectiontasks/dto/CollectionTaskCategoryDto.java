package com.worldline.wcs.web.casemanager.collectiontasks.dto;

public record CollectionTaskCategoryDto(
        String taskCategoryId,
        String taskCategoryNameCn,
        String taskCategoryNameEn,
        long taskCount,
        long newTaskCount,
        long handledCount,
        String type) {
}
