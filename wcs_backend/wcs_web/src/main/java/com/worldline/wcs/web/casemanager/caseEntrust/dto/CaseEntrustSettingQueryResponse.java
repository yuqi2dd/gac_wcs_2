package com.worldline.wcs.web.casemanager.caseEntrust.dto;

import java.util.List;

public record CaseEntrustSettingQueryResponse(
        List<CaseEntrustSettingListItem> list,
        long total,
        int page,
        int size) {
}
