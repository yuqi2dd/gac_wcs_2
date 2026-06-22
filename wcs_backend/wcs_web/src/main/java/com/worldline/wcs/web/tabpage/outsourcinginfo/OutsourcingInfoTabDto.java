package com.worldline.wcs.web.tabpage.outsourcinginfo;

import java.util.List;

public record OutsourcingInfoTabDto(
        OutsourcingInfoCurrentDto currentOutsourcing,
        boolean historyVisible,
        List<OutsourcingInfoHistoryRowDto> historyRecords) {
}
