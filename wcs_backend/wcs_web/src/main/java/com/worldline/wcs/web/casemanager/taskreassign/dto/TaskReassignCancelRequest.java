package com.worldline.wcs.web.casemanager.taskreassign.dto;

import java.util.List;

public record TaskReassignCancelRequest(
        List<String> taskIds,
        String selectScope,
        TaskReassignQueryRequest filters) {
}
