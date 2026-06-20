package com.worldline.wcs.web.casemanager.caseEntrust.dto;

import java.util.List;

public record CaseEntrustPreloadResponse(
        List<String> taskIds,
        String selectedPositionId,
        List<CaseEntrustOptionDto> positionOptions,
        List<CaseEntrustOptionDto> userOptions) {
}
