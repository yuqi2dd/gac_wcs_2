package com.worldline.wcs.web.casemanager.caseEntrust.dto;

import java.util.List;

public record CaseEntrustPreloadRequest(
        List<String> taskIds,
        String targetPositionId) {
}
