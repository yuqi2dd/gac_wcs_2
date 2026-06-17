package com.worldline.wcs.web.casemanager.collectiontasks.dto;

import java.util.List;

public record CollectionTaskBatchDesensitizationResponse(
        int successCount,
        int failCount,
        List<String> failMessages) {
}
