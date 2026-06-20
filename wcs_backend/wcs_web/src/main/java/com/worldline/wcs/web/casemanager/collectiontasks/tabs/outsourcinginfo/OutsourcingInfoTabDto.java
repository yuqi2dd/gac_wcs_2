package com.worldline.wcs.web.casemanager.collectiontasks.tabs.outsourcinginfo;

import java.util.List;

public record OutsourcingInfoTabDto(
        OutsourcingInfoCurrentDto currentOutsourcing,
        boolean historyVisible,
        List<OutsourcingInfoHistoryRowDto> historyRecords) {
}
