package com.worldline.wcs.web.bizparameters.tabpagelink.dto;

import java.util.List;

public record TabPageLinkQueryResponse(
        List<TabPageLinkRow> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last,
        List<TabPageLinkSelectOption> caseTypeList,
        List<TabPageDto> tabPageList,
        List<TabPageLinkSelectOption> taskCategoryList,
        List<TabPageLinkSelectOption> positionList) {
}
