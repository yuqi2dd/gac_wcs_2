package com.worldline.wcs.web.casemanager.taskreassign.dto;

import java.util.List;

public record TaskReassignBatchRequest(
        List<String> taskIds,
        String selectScope,
        TaskReassignQueryRequest filters,
        String targetPsUserId) {
}
