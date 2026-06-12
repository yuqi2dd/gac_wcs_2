package com.worldline.wcs.web.bizparameters.operationlink.dto;

import java.util.List;

public record OperationLinkQueryResponse(
        List<OperationLinkRow> items,
        long total,
        int page,
        int size,
        int pages,
        boolean first,
        boolean last,
        List<OperationLinkSelectOption> operateList,
        List<OperationLinkSelectOption> caseTypeList,
        List<OperationLinkSelectOption> taskCategoryList,
        List<OperationLinkSelectOption> positionList) {
}
