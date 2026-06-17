package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

public record CollectionTaskTransferOptionsResponse(
        String taskId,
        String currentTaskCategoryId,
        String selectedTaskCategoryId,
        String selectedPositionId,
        List<CollectionTaskTransferOptionDto> taskCategories,
        List<CollectionTaskTransferOptionDto> positions,
        List<CollectionTaskTransferOptionDto> users) {
}
