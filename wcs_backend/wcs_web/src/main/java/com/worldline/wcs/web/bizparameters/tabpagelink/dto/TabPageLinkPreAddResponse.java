package com.worldline.wcs.web.bizparameters.tabpagelink.dto;

import java.util.List;

public record TabPageLinkPreAddResponse(
        List<TabPageLinkSelectOption> caseTypeList,
        List<TabPageDto> tabPageList,
        List<TabPageLinkSelectOption> taskCategoryList,
        List<TabPageLinkSelectOption> positionList) {
}
