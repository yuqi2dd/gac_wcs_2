package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

public record CollectionTaskQueryResponse(
        List<CollectionTaskCategoryDto> categories,
        String selectedTaskCategoryId,
        String selectedType,
        List<CollectionTaskListItem> list,
        long total,
        int page,
        int size) {
}
