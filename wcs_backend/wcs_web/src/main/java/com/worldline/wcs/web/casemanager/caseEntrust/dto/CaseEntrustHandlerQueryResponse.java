package com.worldline.wcs.web.casemanager.caseEntrust.dto;

import java.util.List;

public record CaseEntrustHandlerQueryResponse(
        List<CaseEntrustHandlerListItem> list,
        long total,
        int page,
        int size) {
}
