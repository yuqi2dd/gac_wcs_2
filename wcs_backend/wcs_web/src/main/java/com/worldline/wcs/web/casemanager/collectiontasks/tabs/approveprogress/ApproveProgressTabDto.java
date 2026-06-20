package com.worldline.wcs.web.casemanager.collectiontasks.tabs.approveprogress;

import java.util.List;

public record ApproveProgressTabDto(
        String borrowerName,
        int page,
        int size,
        long total,
        List<ApproveProgressRowDto> rows) {
}
