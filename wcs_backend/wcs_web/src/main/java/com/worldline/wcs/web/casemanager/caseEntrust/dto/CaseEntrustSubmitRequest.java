package com.worldline.wcs.web.casemanager.caseEntrust.dto;

import java.util.List;

public record CaseEntrustSubmitRequest(
        List<String> taskIds,
        String targetPositionId,
        List<String> targetUserIds,
        Integer days,
        String remark) {
}
